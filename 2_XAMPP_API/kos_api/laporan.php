<?php
require 'config.php';

$kos = isset($_GET['kos_id']) ? (int)$_GET['kos_id'] : 0;
if ($kos <= 0) {
    fail('kos_id wajib diisi');
}

$sql = "SELECT t.periode, COALESCE(SUM(p.jumlah), 0) AS jml FROM tagihan t JOIN sewa s ON s.id = t.sewa_id JOIN kamar k ON k.id = s.kamar_id LEFT JOIN pembayaran p ON p.tagihan_id = t.id AND p.status = 'berhasil' WHERE k.kos_id = ? GROUP BY t.periode ORDER BY t.periode DESC LIMIT 5";
$q = $pdo->prepare($sql);
$q->execute(array($kos));
$rows = array_reverse($q->fetchAll());

$series = array();
$pemasukan = 0;
$periode = null;
foreach ($rows as $row) {
    $series[] = array(
        'label' => bulan_pendek(date('n', strtotime($row['periode']))),
        'jumlah' => (int)$row['jml']
    );
    $pemasukan = (int)$row['jml'];
    $periode = $row['periode'];
}

$items = array();
$pengeluaran = 0;
if ($periode) {
    $q = $pdo->prepare("SELECT kategori, SUM(jumlah) AS jml FROM pengeluaran WHERE kos_id = ? AND DATE_FORMAT(tanggal, '%Y-%m') = DATE_FORMAT(?, '%Y-%m') GROUP BY kategori ORDER BY jml DESC");
    $q->execute(array($kos, $periode));
    foreach ($q->fetchAll() as $row) {
        $items[] = array('kategori' => $row['kategori'], 'jumlah' => (int)$row['jml']);
        $pengeluaran += (int)$row['jml'];
    }
}

out(array(
    'ok' => true,
    'periode_label' => $periode ? label_periode($periode) : '',
    'pemasukan' => $pemasukan,
    'pengeluaran' => $pengeluaran,
    'series' => $series,
    'pengeluaran_item' => $items
));
