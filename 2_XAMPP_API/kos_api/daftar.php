<?php
require 'config.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    fail('Gunakan metode POST', 405);
}

$b = body();
$nama = trim(isset($b['nama']) ? $b['nama'] : '');
$email = trim(isset($b['email']) ? $b['email'] : '');
$noHp = trim(isset($b['no_hp']) ? $b['no_hp'] : '');
$password = isset($b['password']) ? $b['password'] : '';
$namaKos = trim(isset($b['nama_kos']) ? $b['nama_kos'] : '');
$alamat = trim(isset($b['alamat']) ? $b['alamat'] : '');

if ($nama === '') {
    fail('Nama lengkap wajib diisi');
}
if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    fail('Format email tidak valid');
}
if (strlen($password) < 6) {
    fail('Kata sandi minimal 6 karakter');
}
if ($namaKos === '') {
    fail('Nama kos wajib diisi');
}
if ($alamat === '') {
    $alamat = '-';
}

$q = $pdo->prepare('SELECT id FROM pengguna WHERE email = ?');
$q->execute(array($email));
if ($q->fetch()) {
    fail('Email sudah terdaftar, silakan masuk');
}

try {
    $pdo->beginTransaction();
    $q = $pdo->prepare("INSERT INTO pengguna (nama, email, no_hp, password_hash, peran) VALUES (?, ?, ?, ?, 'pemilik')");
    $q->execute(array($nama, $email, $noHp, hash('sha256', $password)));
    $userId = (int)$pdo->lastInsertId();

    $q = $pdo->prepare('INSERT INTO kos (pemilik_id, nama, alamat) VALUES (?, ?, ?)');
    $q->execute(array($userId, $namaKos, $alamat));
    $kosId = (int)$pdo->lastInsertId();
    $pdo->commit();
} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    fail('Pendaftaran gagal: ' . $e->getMessage(), 500);
}

out(array(
    'ok' => true,
    'user' => array(
        'id' => $userId,
        'nama' => $nama,
        'email' => $email,
        'no_hp' => $noHp,
        'peran' => 'pemilik',
        'kos_id' => $kosId,
        'kos_nama' => $namaKos,
        'sewa_id' => 0,
        'kamar_nomor' => ''
    )
));
