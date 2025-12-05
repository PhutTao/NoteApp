<?php
// config.php
header('Content-Type: application/json; charset=utf-8');

$serverName = "PHUT";  // hoặc tên instance SQL Server của bạn
$connectionInfo = array(
    "Database" => "NoteAppDB",
    "UID"      => "sa",          // tài khoản SQL
    "PWD"      => "22032003",
    "CharacterSet" => "UTF-8"
);

$conn = sqlsrv_connect($serverName, $connectionInfo);

if ($conn === false) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Không kết nối được SQL Server",
        "error"   => sqlsrv_errors()
    ], JSON_UNESCAPED_UNICODE);
    exit;
}
