<?php
require 'config.php';
header('Content-Type: application/json; charset=utf-8');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(["success" => false, "message" => "Chỉ hỗ trợ POST"], JSON_UNESCAPED_UNICODE);
    exit;
}

$data = json_decode(file_get_contents('php://input'), true);
if (!is_array($data)) {
    echo json_encode(["success" => false, "message" => "JSON không hợp lệ"], JSON_UNESCAPED_UNICODE);
    exit;
}

$fullName = trim($data['full_name'] ?? '');
$email    = trim($data['email'] ?? '');
$googleId = trim($data['google_id'] ?? '');

if ($email === '' || $googleId === '') {
    echo json_encode(["success" => false, "message" => "Thiếu email hoặc google_id"], JSON_UNESCAPED_UNICODE);
    exit;
}

/* 1. Tìm user theo GoogleId trước */
$sql = "SELECT UserId, FullName, Email FROM Users WHERE GoogleId = ? OR Email = ?";
$stmt = sqlsrv_query($conn, $sql, [$googleId, $email]);

if ($stmt === false) {
    echo json_encode(["success" => false, "message" => "Lỗi truy vấn", "error" => sqlsrv_errors()], JSON_UNESCAPED_UNICODE);
    exit;
}

if (sqlsrv_has_rows($stmt)) {
    /* Đã có user → trả về thông tin */
    $user = sqlsrv_fetch_array($stmt, SQLSRV_FETCH_ASSOC);

    /* Nếu GoogleId chưa lưu thì cập nhật thêm */
    if ($user['Email'] === $email) {
        $update = "UPDATE Users SET GoogleId = ? WHERE Email = ? AND GoogleId IS NULL";
        sqlsrv_query($conn, $update, [$googleId, $email]);
    }

    echo json_encode([
        "success"   => true,
        "user_id"   => $user['UserId'],
        "full_name" => $user['FullName'],
        "email"     => $user['Email']
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

/* 2. Chưa có user → tự tạo tài khoản mới (không có PasswordHash) */
$insert = "INSERT INTO Users (FullName, Email, PasswordHash, GoogleId) VALUES (?, ?, NULL, ?)";
$stmtIns = sqlsrv_query($conn, $insert, [$fullName, $email, $googleId]);

if ($stmtIns === false) {
    echo json_encode(["success" => false, "message" => "Không tạo được tài khoản Google", "error" => sqlsrv_errors()], JSON_UNESCAPED_UNICODE);
    exit;
}

/* Lấy UserId vừa tạo */
$sqlId = "SELECT UserId FROM Users WHERE Email = ?";
$stmtId = sqlsrv_query($conn, $sqlId, [$email]);
$user = sqlsrv_fetch_array($stmtId, SQLSRV_FETCH_ASSOC);

echo json_encode([
    "success"   => true,
    "user_id"   => $user['UserId'],
    "full_name" => $fullName,
    "email"     => $email
], JSON_UNESCAPED_UNICODE);
