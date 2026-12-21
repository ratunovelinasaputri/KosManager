<?php
require 'config.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $b = body();
    $sewa = isset($b['sewa_id']) ? (int)$b['sewa_id'] : 0;
    $kategori = trim(isset($b['kategori']) ? $b['kategori'] : 'Lainnya');
    $judul = trim(isset($b['judul']) ? $b['judul'] : '');
    $deskripsi = trim(isset($b['deskripsi']) ? $b['deskripsi'] : '');

    if ($sewa <= 0) {
        fail('sewa_id wajib diisi');
    }
    if ($judul === '') {
        fail('Judul pengaduan wajib diisi');
    }
    $q = $pdo->prepare("INSERT INTO pengaduan (sewa_id, kategori, judul, deskripsi, status) VALUES (?, ?, ?, ?, 'diajukan')");
    $q->execute(array($sewa, $kategori, $judul, $deskripsi));
    out(array('ok' => true, 'message' => 'Pengaduan terkirim'));
}

$sewa = isset($_GET['sewa_id']) ? (int)$_GET['sewa_id'] : 0;
if ($sewa <= 0) {
    fail('sewa_id wajib diisi');
}
$q = $pdo->prepare('SELECT id, judul, status, dibuat_pada, selesai_pada FROM pengaduan WHERE sewa_id = ? ORDER BY dibuat_pada DESC');
$q->execute(array($sewa));
$list = array();
foreach ($q->fetchAll() as $row) {
    $info = 'Dikirim ' . label_tanggal($row['dibuat_pada']);
    if ($row['selesai_pada']) {
        $info .= ' · Selesai ' . label_tanggal($row['selesai_pada']);
    }
    $list[] = array(
        'id' => (int)$row['id'],
        'judul' => $row['judul'],
        'info' => $info,
        'status' => $row['status']
    );
}
out(array('ok' => true, 'pengaduan' => $list));
