<?php
require 'config.php';
header('Content-Type: application/json; charset=utf-8');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "Chỉ hỗ trợ POST"
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$data = json_decode(file_get_contents('php://input'), true);
if (!is_array($data)) {
    echo json_encode([
        "success" => false,
        "message" => "JSON không hợp lệ"
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$userId = intval($data['user_id'] ?? 0);
$noteId = intval($data['note_id'] ?? 0);

if ($userId <= 0 || $noteId <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "Thiếu user_id hoặc note_id"
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$sql = "
    SELECT NoteId, Title, Content, IsBold, Color, ReminderAt, CreatedAt, UpdatedAt
    FROM Notes
    WHERE UserId = ? AND NoteId = ?
";
$stmt = sqlsrv_query($conn, $sql, [$userId, $noteId]);

if ($stmt === false) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Lỗi khi lấy ghi chú",
        "error"   => sqlsrv_errors()
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

if (!sqlsrv_fetch($stmt)) {
    echo json_encode([
        "success" => false,
        "message" => "Không tìm thấy ghi chú"
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$row = sqlsrv_get_field; // (chỉ là placeholder, xuống dưới dùng sqlsrv_get_field từng cột)

sqlsrv_fetch($stmt);
$createdAt = sqlsrv_get_field($stmt, 6); // index theo thứ tự SELECT
$updatedAt = sqlsrv_get_field($stmt, 7);
$reminderAt = sqlsrv_get_field($stmt, 5);

if ($createdAt instanceof DateTime) {
    $createdAt = $createdAt->format('Y-m-d H:i:s');
}
if ($updatedAt instanceof DateTime) {
    $updatedAt = $updatedAt->format('Y-m-d H:i:s');
}
if ($reminderAt instanceof DateTime) {
    $reminderAt = $reminderAt->format('Y-m-d H:i:s');
} elseif ($reminderAt === null) {
    $reminderAt = null;
}

// Đọc lại từ đầu cho rõ ràng hơn:
sqlsrv_fetch($stmt, SQLSRV_SCROLL_FIRST);
$row = sqlsrv_fetch_array($stmt, SQLSRV_FETCH_ASSOC);

if ($row['CreatedAt'] instanceof DateTime) {
    $row['CreatedAt'] = $row['CreatedAt']->format('Y-m-d H:i:s');
}
if ($row['UpdatedAt'] instanceof DateTime) {
    $row['UpdatedAt'] = $row['UpdatedAt']->format('Y-m-d H:i:s');
}
if ($row['ReminderAt'] instanceof DateTime) {
    $row['ReminderAt'] = $row['ReminderAt']->format('Y-m-d H:i:s');
} elseif ($row['ReminderAt'] === null) {
    $row['ReminderAt'] = null;
}

echo json_encode([
    "success" => true,
    "note"    => [
        "note_id"     => (int)$row['NoteId'],
        "title"       => (string)$row['Title'],
        "content"     => (string)$row['Content'],
        "is_bold"     => (int)$row['IsBold'],
        "color"       => $row['Color'],
        "reminder_at" => $row['ReminderAt'],
        "created_at"  => $row['CreatedAt'],
        "updated_at"  => $row['UpdatedAt']
    ]
], JSON_UNESCAPED_UNICODE);
