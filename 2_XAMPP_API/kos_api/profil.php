<?php
require 'config.php';

$user = isset($_GET['user_id']) ? (int)$_GET['user_id'] : 0;
if ($user <= 0) {
    fail('user_id wajib diisi');
}

$sql = "SELECT u.nama, u.email, u.no_hp, s.tanggal_masuk, s.deposit, k.nomor, ko.id AS kos_id, ko.nama AS kos_nama FROM pengguna u JOIN sewa s ON s.penyewa_id = u.id AND s.status = 'aktif' JOIN kamar k ON k.id = s.kamar_id JOIN kos ko ON ko.id = k.kos_id WHERE u.id = ? LIMIT 1";
$q = $pdo->prepare($sql);
$q->execute(array($user));
$p = $q->fetch();
if (!$p) {
    fail('Profil tidak ditemukan', 404);
}

$q = $pdo->prepare('SELECT COUNT(*) AS jml FROM pengumuman WHERE kos_id = ?');
$q->execute(array($p['kos_id']));
$jml = (int)$q->fetch()['jml'];

out(array(
    'ok' => true,
    'nama' => $p['nama'],
    'email' => $p['email'],
    'no_hp' => $p['no_hp'] ? $p['no_hp'] : '-',
    'kamar' => $p['nomor'],
    'kos_nama' => $p['kos_nama'],
    'mulai_sewa' => label_tanggal($p['tanggal_masuk']),
    'deposit' => (int)$p['deposit'],
    'pengumuman' => $jml
));
