<?php
require 'config.php';

$q = $pdo->query('SELECT COUNT(*) AS jml FROM pengguna');
$row = $q->fetch();
out(array(
    'ok' => true,
    'message' => 'Berhasil! Server dan database terhubung (' . (int)$row['jml'] . ' akun terdaftar)'
));
