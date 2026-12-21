<?php
require 'config.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    fail('Gunakan metode POST', 405);
}

$b = body();
$id = isset($b['user_id']) ? (int)$b['user_id'] : 0;
$nama = trim(isset($b['nama']) ? $b['nama'] : '');
$email = trim(isset($b['email']) ? $b['email'] : '');
$noHp = trim(isset($b['no_hp']) ? $b['no_hp'] : '');
$passwordBaru = isset($b['password_baru']) ? $b['password_baru'] : '';

if ($id <= 0) {
    fail('user_id wajib diisi');
}
if ($nama === '') {
    fail('Nama lengkap wajib diisi');
}
if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    fail('Format email tidak valid');
}
if ($passwordBaru !== '' && strlen($passwordBaru) < 6) {
    fail('Kata sandi baru minimal 6 karakter');
}

$q = $pdo->prepare('SELECT id FROM pengguna WHERE id = ?');
$q->execute(array($id));
if (!$q->fetch()) {
    fail('Akun tidak ditemukan', 404);
}

$q = $pdo->prepare('SELECT id FROM pengguna WHERE email = ? AND id <> ?');
$q->execute(array($email, $id));
if ($q->fetch()) {
    fail('Email sudah dipakai akun lain');
}

if ($passwordBaru !== '') {
    $q = $pdo->prepare('UPDATE pengguna SET nama = ?, email = ?, no_hp = ?, password_hash = ? WHERE id = ?');
    $q->execute(array($nama, $email, $noHp, hash('sha256', $passwordBaru), $id));
} else {
    $q = $pdo->prepare('UPDATE pengguna SET nama = ?, email = ?, no_hp = ? WHERE id = ?');
    $q->execute(array($nama, $email, $noHp, $id));
}

out(array(
    'ok' => true,
    'message' => 'Data akun disimpan',
    'user' => array('id' => $id, 'nama' => $nama, 'email' => $email, 'no_hp' => $noHp)
));
