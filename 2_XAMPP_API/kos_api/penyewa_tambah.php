<?php
require 'config.php';

function parse_tanggal($s) {
    $s = trim($s);
    if ($s === '') {
        return date('Y-m-d');
    }
    $d = DateTime::createFromFormat('d/m/Y', $s);
    if ($d) {
        return $d->format('Y-m-d');
    }
    $d = DateTime::createFromFormat('Y-m-d', $s);
    if ($d) {
        return $d->format('Y-m-d');
    }
    return null;
}

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    fail('Gunakan metode POST', 405);
}

$b = body();
$kamar = isset($b['kamar_id']) ? (int)$b['kamar_id'] : 0;
$nama = trim(isset($b['nama']) ? $b['nama'] : '');
$noHp = trim(isset($b['no_hp']) ? $b['no_hp'] : '');
$deposit = isset($b['deposit']) ? (int)preg_replace('/[^0-9]/', '', (string)$b['deposit']) : 0;
$tanggal = parse_tanggal(isset($b['tanggal_masuk']) ? $b['tanggal_masuk'] : '');

if ($nama === '') {
    fail('Nama lengkap wajib diisi');
}
if ($kamar <= 0) {
    fail('Pilih kamar terlebih dahulu');
}
if ($tanggal === null) {
    fail('Format tanggal masuk harus dd/mm/yyyy');
}

$q = $pdo->prepare('SELECT id, harga_bulanan, status FROM kamar WHERE id = ?');
$q->execute(array($kamar));
$k = $q->fetch();
if (!$k) {
    fail('Kamar tidak ditemukan', 404);
}
if ($k['status'] !== 'kosong') {
    fail('Kamar ini tidak kosong');
}

$email = trim(isset($b['email']) ? $b['email'] : '');
$password = isset($b['password']) ? $b['password'] : '';
if ($password === '') {
    $password = 'password123';
}
if (strlen($password) < 6) {
    fail('Kata sandi awal minimal 6 karakter');
}

if ($email !== '') {
    if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
        fail('Format email tidak valid');
    }
    $c = $pdo->prepare('SELECT id FROM pengguna WHERE email = ?');
    $c->execute(array($email));
    if ($c->fetch()) {
        fail('Email sudah terdaftar');
    }
} else {
    $first = strtolower(preg_replace('/[^a-zA-Z0-9]/', '', explode(' ', $nama)[0]));
    if ($first === '') {
        $first = 'penyewa';
    }
    for ($i = 0; $i < 20; $i++) {
        $try = $first . rand(100, 999) . '@kos.com';
        $c = $pdo->prepare('SELECT id FROM pengguna WHERE email = ?');
        $c->execute(array($try));
        if (!$c->fetch()) {
            $email = $try;
            break;
        }
    }
    if ($email === '') {
        fail('Gagal membuat email akun, coba lagi', 500);
    }
}

$periode = date('Y-m-01', strtotime($tanggal));
$jatuhTempo = date('Y-m-d', strtotime($periode . ' +14 days'));
$harga = (int)$k['harga_bulanan'];
$listrikAir = 100000;

try {
    $pdo->beginTransaction();

    $q = $pdo->prepare("INSERT INTO pengguna (nama, email, no_hp, password_hash, peran) VALUES (?, ?, ?, ?, 'penyewa')");
    $q->execute(array($nama, $email, $noHp, hash('sha256', $password)));
    $userId = (int)$pdo->lastInsertId();

    $q = $pdo->prepare("INSERT INTO sewa (kamar_id, penyewa_id, tanggal_masuk, deposit, status) VALUES (?, ?, ?, ?, 'aktif')");
    $q->execute(array($kamar, $userId, $tanggal, $deposit));
    $sewaId = (int)$pdo->lastInsertId();

    $q = $pdo->prepare("UPDATE kamar SET status = 'terisi' WHERE id = ?");
    $q->execute(array($kamar));

    $q = $pdo->prepare("INSERT INTO tagihan (sewa_id, periode, biaya_sewa, biaya_listrik_air, total, jatuh_tempo, status) VALUES (?, ?, ?, ?, ?, ?, 'belum_bayar')");
    $q->execute(array($sewaId, $periode, $harga, $listrikAir, $harga + $listrikAir, $jatuhTempo));

    $pdo->commit();
} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    fail('Gagal menyimpan penyewa: ' . $e->getMessage(), 500);
}

out(array(
    'ok' => true,
    'message' => 'Penyewa disimpan. Akun login: ' . $email,
    'sewa_id' => $sewaId
));
