<?php
require 'config.php';

$kos = isset($_GET['kos_id']) ? (int)$_GET['kos_id'] : 0;
if ($kos <= 0) {
    fail('kos_id wajib diisi');
}

$q = $pdo->prepare('SELECT id, judul, isi, dibuat_pada FROM pengumuman WHERE kos_id = ? ORDER BY dibuat_pada DESC, id DESC');
$q->execute(array($kos));
$list = array();
foreach ($q->fetchAll() as $row) {
    $list[] = array(
        'id' => (int)$row['id'],
        'judul' => $row['judul'],
        'isi' => $row['isi'],
        'tanggal' => label_tanggal($row['dibuat_pada'])
    );
}
out(array('ok' => true, 'pengumuman' => $list));
