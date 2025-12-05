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

$email    = trim($data['email'] ?? '');
$password = trim($data['password'] ?? '');

if ($email === '' || $password === '') {
    echo json_encode([
        "success" => false,
        "message" => "Thiếu email hoặc mật khẩu"
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

// Lấy user theo email
$sql  = "SELECT UserId, FullName, Email, PasswordHash 
         FROM Users 
         WHERE Email = ?";
$params = [$email];

$stmt = sqlsrv_query($conn, $sql, $params);

if ($stmt === false) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Lỗi truy vấn dữ liệu",
        "error"   => sqlsrv_errors()
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

// Không có user
if (!sqlsrv_has_rows($stmt)) {
    echo json_encode([
        "success" => false,
        "message" => "Email hoặc mật khẩu không đúng"
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

// Lấy dữ liệu user
$user = sqlsrv_fetch_array($stmt, SQLSRV_FETCH_ASSOC);

// Kiểm tra mật khẩu
// PasswordHash được lưu từ register.php bằng password_hash
if ($user['PasswordHash'] === null || !password_verify($password, $user['PasswordHash'])) {
    echo json_encode([
        "success" => false,
        "message" => "Email hoặc mật khẩu không đúng"
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

// (tuỳ chọn) sinh token nếu muốn sync nhiều thiết bị
$token = bin2hex(random_bytes(16));

echo json_encode([
    "success"   => true,
    "message"   => "Đăng nhập thành công",
    "user_id"   => $user['UserId'],
    "full_name" => $user['FullName'],
    "email"     => $user['Email'],
    "token"     => $token
], JSON_UNESCAPED_UNICODE);

// Giải phóng tài nguyên
sqlsrv_free_stmt($stmt);
