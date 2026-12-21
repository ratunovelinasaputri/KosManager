<?php
require 'config.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $b = body();
    $kos = isset($b['kos_id']) ? (int)$b['kos_id'] : 0;
    $nomor = trim(isset($b['nomor']) ? $b['nomor'] : '');
    $tipe = trim(isset($b['tipe']) ? $b['tipe'] : 'AC');
    $harga = isset($b['harga_bulanan']) ? (int)$b['harga_bulanan'] : 0;

    if ($kos <= 0 || $nomor === '') {
        fail('Nomor kamar wajib diisi');
    }
    if ($harga <= 0) {
        fail('Harga per bulan harus lebih dari 0');
    }
    $q = $pdo->prepare('SELECT id FROM kamar WHERE kos_id = ? AND nomor = ?');
    $q->execute(array($kos, $nomor));
    if ($q->fetch()) {
        fail('Nomor kamar sudah ada');
    }
    $q = $pdo->prepare("INSERT INTO kamar (kos_id, nomor, tipe, harga_bulanan, status) VALUES (?, ?, ?, ?, 'kosong')");
    $q->execute(array($kos, $nomor, $tipe, $harga));
    out(array('ok' => true, 'message' => 'Kamar ' . $nomor . ' ditambahkan'));
}

$kos = isset($_GET['kos_id']) ? (int)$_GET['kos_id'] : 0;
$status = isset($_GET['status']) ? $_GET['status'] : '';
if ($kos <= 0) {
    fail('kos_id wajib diisi');
}

$sql = "SELECT k.id, k.nomor, k.tipe, k.harga_bulanan, k.status, s.id AS sewa_id, u.nama AS penyewa FROM kamar k LEFT JOIN sewa s ON s.kamar_id = k.id AND s.status = 'aktif' LEFT JOIN pengguna u ON u.id = s.penyewa_id WHERE k.kos_id = ?";
$params = array($kos);
if ($status !== '') {
    $sql .= ' AND k.status = ?';
    $params[] = $status;
}
$sql .= ' ORDER BY k.nomor';
$q = $pdo->prepare($sql);
$q->execute($params);

$list = array();
foreach ($q->fetchAll() as $row) {
    $list[] = array(
        'id' => (int)$row['id'],
        'nomor' => $row['nomor'],
        'tipe' => $row['tipe'],
        'harga' => (int)$row['harga_bulanan'],
        'status' => $row['status'],
        'sewa_id' => $row['sewa_id'] ? (int)$row['sewa_id'] : 0,
        'penyewa' => $row['penyewa'] ? $row['penyewa'] : ''
    );
}
out(array('ok' => true, 'kamar' => $list));
