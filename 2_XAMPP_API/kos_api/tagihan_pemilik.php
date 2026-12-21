<?php
require 'config.php';

$kos = isset($_GET['kos_id']) ? (int)$_GET['kos_id'] : 0;
if ($kos <= 0) {
    fail('kos_id wajib diisi');
}

$q = $pdo->prepare('SELECT MAX(t.periode) AS p FROM tagihan t JOIN sewa s ON s.id = t.sewa_id JOIN kamar k ON k.id = s.kamar_id WHERE k.kos_id = ?');
$q->execute(array($kos));
$periode = $q->fetch()['p'];

$list = array();
if ($periode) {
    $sql = 'SELECT t.id, k.nomor, u.nama, t.total, t.jatuh_tempo, ' . status_sql() . ' AS status FROM tagihan t JOIN sewa s ON s.id = t.sewa_id JOIN kamar k ON k.id = s.kamar_id JOIN pengguna u ON u.id = s.penyewa_id WHERE k.kos_id = ? AND t.periode = ? ORDER BY (t.status = \'lunas\'), t.jatuh_tempo, k.nomor';
    $q = $pdo->prepare($sql);
    $q->execute(array($kos, $periode));
    foreach ($q->fetchAll() as $row) {
        $list[] = array(
            'tagihan_id' => (int)$row['id'],
            'kamar' => $row['nomor'],
            'nama' => $row['nama'],
            'total' => (int)$row['total'],
            'jatuh_tempo' => label_tanggal($row['jatuh_tempo']),
            'status' => $row['status']
        );
    }
}

out(array(
    'ok' => true,
    'periode_label' => $periode ? label_periode($periode) : '',
    'tagihan' => $list
));
