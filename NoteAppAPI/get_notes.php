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
if ($userId <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "Thiếu hoặc sai user_id"
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$sql = "
    SELECT NoteId, Title, Content, IsBold, Color, ReminderAt, CreatedAt, UpdatedAt
    FROM Notes
    WHERE UserId = ?
    ORDER BY CreatedAt DESC
";
$stmt = sqlsrv_query($conn, $sql, [$userId]);

if ($stmt === false) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Lỗi khi lấy ghi chú",
        "error"   => sqlsrv_errors()
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$notes = [];

while ($row = sqlsrv_fetch_array($stmt, SQLSRV_FETCH_ASSOC)) {
    $createdAt = $row['CreatedAt'];
    $updatedAt = $row['UpdatedAt'];
    $reminderAt = $row['ReminderAt'];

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

    $notes[] = [
        "note_id"     => (int)$row['NoteId'],
        "title"       => (string)$row['Title'],
        "content"     => (string)$row['Content'],
        "is_bold"     => (int)$row['IsBold'],
        "color"       => $row['Color'],
        "reminder_at" => $reminderAt,
        "created_at"  => $createdAt,
        "updated_at"  => $updatedAt
    ];
}

echo json_encode([
    "success" => true,
    "notes"   => $notes
], JSON_UNESCAPED_UNICODE);
