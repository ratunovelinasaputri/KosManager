<?php
// Konfigurasi koneksi database XAMPP (bawaan: user root, tanpa kata sandi)
$DB_HOST = '127.0.0.1';
$DB_NAME = 'kos_manager';
$DB_USER = 'root';
$DB_PASS = '';

header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Headers: Content-Type');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
if (isset($_SERVER['REQUEST_METHOD']) && $_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    exit;
}

function out($data, $code = 200) {
    http_response_code($code);
    echo json_encode($data, JSON_UNESCAPED_UNICODE);
    exit;
}

function fail($message, $code = 400) {
    out(array('ok' => false, 'message' => $message), $code);
}

try {
    $pdo = new PDO(
        'mysql:host=' . $DB_HOST . ';dbname=' . $DB_NAME . ';charset=utf8mb4',
        $DB_USER,
        $DB_PASS,
        array(
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC
        )
    );
} catch (Exception $e) {
    fail('Koneksi database gagal. Pastikan MySQL di XAMPP menyala dan database kos_manager sudah diimpor.', 500);
}

function body() {
    $raw = file_get_contents('php://input');
    $json = json_decode($raw, true);
    if (is_array($json)) {
        return $json;
    }
    return $_POST;
}

function bulan_nama($m) {
    $n = array('', 'Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni', 'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember');
    return $n[(int)$m];
}

function bulan_pendek($m) {
    $n = array('', 'Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des');
    return $n[(int)$m];
}

function label_periode($date) {
    if (!$date) {
        return '';
    }
    $t = strtotime($date);
    return bulan_nama(date('n', $t)) . ' ' . date('Y', $t);
}

function label_tanggal($date) {
    if (!$date) {
        return '';
    }
    $t = strtotime($date);
    return date('j', $t) . ' ' . bulan_pendek(date('n', $t)) . ' ' . date('Y', $t);
}

// Status tagihan: yang belum dibayar dan lewat jatuh tempo otomatis dianggap terlambat
function status_sql() {
    return "CASE WHEN t.status = 'belum_bayar' AND t.jatuh_tempo < CURDATE() THEN 'terlambat' ELSE t.status END";
}
