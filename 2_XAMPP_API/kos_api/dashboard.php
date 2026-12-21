<?php
require 'config.php';

$kos = isset($_GET['kos_id']) ? (int)$_GET['kos_id'] : 0;
if ($kos <= 0) {
    fail('kos_id wajib diisi');
}

$q = $pdo->prepare('SELECT nama FROM kos WHERE id = ?');
$q->execute(array($kos));
$k = $q->fetch();
if (!$k) {
    fail('Kos tidak ditemukan', 404);
}

$q = $pdo->prepare("SELECT COUNT(*) AS total, COALESCE(SUM(status = 'terisi'), 0) AS terisi FROM kamar WHERE kos_id = ?");
$q->execute(array($kos));
$r = $q->fetch();

$q = $pdo->prepare('SELECT MAX(t.periode) AS p FROM tagihan t JOIN sewa s ON s.id = t.sewa_id JOIN kamar k ON k.id = s.kamar_id WHERE k.kos_id = ?');
$q->execute(array($kos));
$periode = $q->fetch()['p'];

$pendapatan = 0;
$target = 0;
$due = array();

if ($periode) {
    $q = $pdo->prepare('SELECT COALESCE(SUM(t.total), 0) AS jml FROM tagihan t JOIN sewa s ON s.id = t.sewa_id JOIN kamar k ON k.id = s.kamar_id WHERE k.kos_id = ? AND t.periode = ?');
    $q->execute(array($kos, $periode));
    $target = (int)$q->fetch()['jml'];

    $q = $pdo->prepare("SELECT COALESCE(SUM(p.jumlah), 0) AS jml FROM pembayaran p JOIN tagihan t ON t.id = p.tagihan_id JOIN sewa s ON s.id = t.sewa_id JOIN kamar k ON k.id = s.kamar_id WHERE k.kos_id = ? AND t.periode = ? AND p.status = 'berhasil'");
    $q->execute(array($kos, $periode));
    $pendapatan = (int)$q->fetch()['jml'];

    $sql = 'SELECT t.id, k.nomor, u.nama, t.jatuh_tempo, ' . status_sql() . ' AS status FROM tagihan t JOIN sewa s ON s.id = t.sewa_id JOIN kamar k ON k.id = s.kamar_id JOIN pengguna u ON u.id = s.penyewa_id WHERE k.kos_id = ? AND t.periode = ? AND t.status <> \'lunas\' ORDER BY t.jatuh_tempo, k.nomor';
    $q = $pdo->prepare($sql);
    $q->execute(array($kos, $periode));
    foreach ($q->fetchAll() as $row) {
        $due[] = array(
            'tagihan_id' => (int)$row['id'],
            'kamar' => $row['nomor'],
            'nama' => $row['nama'],
            'jatuh_tempo' => label_tanggal($row['jatuh_tempo']),
            'status' => $row['status']
        );
    }
}

out(array(
    'ok' => true,
    'kos_nama' => $k['nama'],
    'periode_label' => $periode ? label_periode($periode) : '',
    'pendapatan' => $pendapatan,
    'target' => $target,
    'kamar_total' => (int)$r['total'],
    'kamar_terisi' => (int)$r['terisi'],
    'belum_bayar' => count($due),
    'jatuh_tempo' => $due
));
