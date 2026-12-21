<?php
require 'config.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    fail('Gunakan metode POST', 405);
}
$b = body();
$tagihan = isset($b['tagihan_id']) ? (int)$b['tagihan_id'] : 0;
$sewa = isset($b['sewa_id']) ? (int)$b['sewa_id'] : 0;

if ($tagihan <= 0 && $sewa > 0) {
    $q = $pdo->prepare("SELECT id FROM tagihan WHERE sewa_id = ? AND status <> 'lunas' ORDER BY periode DESC LIMIT 1");
    $q->execute(array($sewa));
    $row = $q->fetch();
    if (!$row) {
        fail('Tidak ada tagihan yang belum dibayar');
    }
    $tagihan = (int)$row['id'];
}
if ($tagihan <= 0) {
    fail('tagihan_id atau sewa_id wajib diisi');
}

$q = $pdo->prepare('SELECT u.nama FROM tagihan t JOIN sewa s ON s.id = t.sewa_id JOIN pengguna u ON u.id = s.penyewa_id WHERE t.id = ?');
$q->execute(array($tagihan));
$r = $q->fetch();
if (!$r) {
    fail('Tagihan tidak ditemukan', 404);
}

$q = $pdo->prepare('INSERT INTO pengingat (tagihan_id) VALUES (?)');
$q->execute(array($tagihan));
out(array('ok' => true, 'message' => 'Pengingat tercatat untuk ' . $r['nama']));
