<?php
require 'config.php';

$sewa = isset($_GET['sewa_id']) ? (int)$_GET['sewa_id'] : 0;
if ($sewa <= 0) {
    fail('sewa_id wajib diisi');
}

$q = $pdo->prepare('SELECT s.id, s.tanggal_masuk, s.deposit, s.status, u.nama, u.no_hp, k.nomor FROM sewa s JOIN pengguna u ON u.id = s.penyewa_id JOIN kamar k ON k.id = s.kamar_id WHERE s.id = ?');
$q->execute(array($sewa));
$s = $q->fetch();
if (!$s) {
    fail('Data penyewa tidak ditemukan', 404);
}

$sql = 'SELECT t.periode, ' . status_sql() . ' AS status FROM tagihan t WHERE t.sewa_id = ? ORDER BY t.periode DESC LIMIT 3';
$q = $pdo->prepare($sql);
$q->execute(array($sewa));
$tagihan = array();
foreach ($q->fetchAll() as $row) {
    $tagihan[] = array('periode_label' => label_periode($row['periode']), 'status' => $row['status']);
}

out(array(
    'ok' => true,
    'sewa_id' => (int)$s['id'],
    'nama' => $s['nama'],
    'no_hp' => $s['no_hp'] ? $s['no_hp'] : '-',
    'kamar' => $s['nomor'],
    'tanggal_masuk' => label_tanggal($s['tanggal_masuk']),
    'deposit' => (int)$s['deposit'],
    'status' => $s['status'],
    'tagihan' => $tagihan
));
