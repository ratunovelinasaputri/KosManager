<?php
require 'config.php';

$b = body();
$email = trim(isset($b['email']) ? $b['email'] : '');
$password = isset($b['password']) ? $b['password'] : '';
$peran = isset($b['peran']) ? $b['peran'] : '';

if ($email === '' || $password === '') {
    fail('Email dan kata sandi wajib diisi');
}

$q = $pdo->prepare('SELECT id, nama, email, no_hp, peran FROM pengguna WHERE email = ? AND password_hash = ? AND peran = ?');
$q->execute(array($email, hash('sha256', $password), $peran));
$u = $q->fetch();
if (!$u) {
    fail('Email, kata sandi, atau peran salah', 401);
}

$user = array(
    'id' => (int)$u['id'],
    'nama' => $u['nama'],
    'email' => $u['email'],
    'no_hp' => $u['no_hp'] ? $u['no_hp'] : '',
    'peran' => $u['peran'],
    'kos_id' => 0,
    'kos_nama' => '',
    'sewa_id' => 0,
    'kamar_nomor' => ''
);

if ($u['peran'] === 'pemilik') {
    $q = $pdo->prepare('SELECT id, nama FROM kos WHERE pemilik_id = ? LIMIT 1');
    $q->execute(array($u['id']));
    $k = $q->fetch();
    if ($k) {
        $user['kos_id'] = (int)$k['id'];
        $user['kos_nama'] = $k['nama'];
    }
} else {
    $q = $pdo->prepare("SELECT s.id AS sewa_id, k.nomor, ko.id AS kos_id, ko.nama AS kos_nama FROM sewa s JOIN kamar k ON k.id = s.kamar_id JOIN kos ko ON ko.id = k.kos_id WHERE s.penyewa_id = ? AND s.status = 'aktif' LIMIT 1");
    $q->execute(array($u['id']));
    $s = $q->fetch();
    if (!$s) {
        fail('Akun ini tidak memiliki sewa aktif', 403);
    }
    $user['sewa_id'] = (int)$s['sewa_id'];
    $user['kamar_nomor'] = $s['nomor'];
    $user['kos_id'] = (int)$s['kos_id'];
    $user['kos_nama'] = $s['kos_nama'];
}

out(array('ok' => true, 'user' => $user));
