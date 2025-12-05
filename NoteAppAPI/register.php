<?php
require 'config.php';

header('Content-Type: application/json; charset=utf-8');

// Chỉ cho phép POST
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "Chỉ hỗ trợ phương thức POST"
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

// Đọc JSON body
$raw = file_get_contents('php://input');
$data = json_decode($raw, true);

if (!is_array($data)) {
    echo json_encode([
        "success" => false,
        "message" => "JSON không hợp lệ"
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$fullName = trim($data['full_name'] ?? '');
$email    = trim($data['email'] ?? '');
$password = trim($data['password'] ?? '');

if ($fullName === '' || $email === '' || $password === '') {
    echo json_encode([
        "success" => false,
        "message" => "Thiếu họ tên, email hoặc mật khẩu"
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

// 1. Kiểm tra email đã tồn tại chưa
$sqlCheck   = "SELECT 1 FROM Users WHERE Email = ?";
$paramsChk  = [$email];
$stmtCheck  = sqlsrv_query($conn, $sqlCheck, $paramsChk);

if ($stmtCheck === false) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Lỗi kiểm tra email",
        "error"   => sqlsrv_errors()
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

if (sqlsrv_has_rows($stmtCheck)) {
    echo json_encode([
        "success" => false,
        "message" => "Email đã tồn tại"
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

// 2. Hash mật khẩu
$passwordHash = password_hash($password, PASSWORD_BCRYPT);

// 3. Thêm user mới
$sqlInsert = "INSERT INTO Users (FullName, Email, PasswordHash)
              VALUES (?, ?, ?)";
$paramsIns = [$fullName, $email, $passwordHash];

$stmtIns = sqlsrv_query($conn, $sqlInsert, $paramsIns);

if ($stmtIns === false) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Lỗi khi tạo tài khoản",
        "error"   => sqlsrv_errors()
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

echo json_encode([
    "success" => true,
    "message" => "Đăng ký thành công"
], JSON_UNESCAPED_UNICODE);

// Giải phóng
sqlsrv_free_stmt($stmtCheck);
sqlsrv_free_stmt($stmtIns);
