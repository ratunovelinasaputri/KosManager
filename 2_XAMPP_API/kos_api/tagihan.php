<?php
require 'config.php';

$sewa = isset($_GET['sewa_id']) ? (int)$_GET['sewa_id'] : 0;
if ($sewa <= 0) {
    fail('sewa_id wajib diisi');
}

$sql = 'SELECT t.id, t.periode, t.biaya_sewa, t.biaya_listrik_air, t.total, t.jatuh_tempo, ' . status_sql() . ' AS status, k.nomor FROM tagihan t JOIN sewa s ON s.id = t.sewa_id JOIN kamar k ON k.id = s.kamar_id WHERE t.sewa_id = ? ORDER BY t.periode DESC';
$q = $pdo->prepare($sql);
$q->execute(array($sewa));
$all = $q->fetchAll();

$bill = null;
$riwayat = array();
foreach ($all as $i => $row) {
    if ($i === 0) {
        $bill = array(
            'tagihan_id' => (int)$row['id'],
            'kamar' => $row['nomor'],
            'periode_label' => label_periode($row['periode']),
            'total' => (int)$row['total'],
            'sewa' => (int)$row['biaya_sewa'],
            'listrik_air' => (int)$row['biaya_listrik_air'],
            'jatuh_tempo' => label_tanggal($row['jatuh_tempo']),
            'status' => $row['status']
        );
    } elseif (count($riwayat) < 5) {
        $riwayat[] = array('periode_label' => label_periode($row['periode']), 'status' => $row['status']);
    }
}

out(array('ok' => true, 'tagihan' => $bill, 'riwayat' => $riwayat));
