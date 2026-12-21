<?php
require 'config.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    fail('Gunakan metode POST', 405);
}
$b = body();
$tagihan = isset($b['tagihan_id']) ? (int)$b['tagihan_id'] : 0;
$metode = isset($b['metode']) ? $b['metode'] : '';
$labels = array('transfer' => 'Transfer bank', 'qris' => 'QRIS', 'dompet_digital' => 'Dompet digital');

if ($tagihan <= 0) {
    fail('tagihan_id wajib diisi');
}
if (!isset($labels[$metode])) {
    fail('Metode pembayaran tidak valid');
}

$q = $pdo->prepare('SELECT t.id, t.total, t.status, t.periode, k.nomor FROM tagihan t JOIN sewa s ON s.id = t.sewa_id JOIN kamar k ON k.id = s.kamar_id WHERE t.id = ?');
$q->execute(array($tagihan));
$t = $q->fetch();
if (!$t) {
    fail('Tagihan tidak ditemukan', 404);
}
if ($t['status'] === 'lunas') {
    fail('Tagihan ini sudah lunas');
}

try {
    $pdo->beginTransaction();
    $q = $pdo->prepare("INSERT INTO pembayaran (tagihan_id, jumlah, metode, status, dibayar_pada) VALUES (?, ?, ?, 'berhasil', NOW())");
    $q->execute(array($tagihan, $t['total'], $metode));
    $payId = (int)$pdo->lastInsertId();
    $ref = 'TRX-' . str_pad((string)$payId, 4, '0', STR_PAD_LEFT);

    $q = $pdo->prepare('UPDATE pembayaran SET referensi = ? WHERE id = ?');
    $q->execute(array($ref, $payId));

    $q = $pdo->prepare("UPDATE tagihan SET status = 'lunas' WHERE id = ?");
    $q->execute(array($tagihan));
    $pdo->commit();
} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    fail('Pembayaran gagal diproses', 500);
}

out(array(
    'ok' => true,
    'jumlah' => (int)$t['total'],
    'kamar' => $t['nomor'],
    'periode_label' => label_periode($t['periode']),
    'metode_label' => $labels[$metode],
    'referensi' => $ref,
    'tanggal' => label_tanggal(date('Y-m-d')),
    'status' => 'Lunas'
));
