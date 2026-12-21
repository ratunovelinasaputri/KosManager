<?php
require 'config.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    fail('Gunakan metode POST', 405);
}
$b = body();
$sewa = isset($b['sewa_id']) ? (int)$b['sewa_id'] : 0;
if ($sewa <= 0) {
    fail('sewa_id wajib diisi');
}

$q = $pdo->prepare("SELECT id, kamar_id FROM sewa WHERE id = ? AND status = 'aktif'");
$q->execute(array($sewa));
$s = $q->fetch();
if (!$s) {
    fail('Sewa aktif tidak ditemukan', 404);
}

try {
    $pdo->beginTransaction();
    $q = $pdo->prepare("UPDATE sewa SET status = 'selesai', tanggal_keluar = CURDATE() WHERE id = ?");
    $q->execute(array($sewa));
    $q = $pdo->prepare("UPDATE kamar SET status = 'kosong' WHERE id = ?");
    $q->execute(array($s['kamar_id']));
    $pdo->commit();
} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    fail('Gagal mengakhiri sewa', 500);
}
out(array('ok' => true, 'message' => 'Sewa diakhiri, kamar kembali kosong'));
