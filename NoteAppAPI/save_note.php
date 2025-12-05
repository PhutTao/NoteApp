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

$userId     = intval($data['user_id']  ?? 0);
$noteId     = intval($data['note_id']  ?? 0);   // 0 hoặc không gửi = tạo mới
$title      = trim($data['title']      ?? '');
$content    = trim($data['content']    ?? '');
$isBold     = intval($data['is_bold']  ?? 0) ? 1 : 0;
$color      = trim($data['color']      ?? '');
$reminderAt = trim($data['reminder_at'] ?? '');  // chuỗi "yyyy-MM-dd HH:mm:ss" hoặc rỗng

if ($userId <= 0 || $title === '' && $content === '') {
    echo json_encode([
        "success" => false,
        "message" => "Thiếu user_id hoặc nội dung ghi chú"
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$reminderParam = ($reminderAt === '') ? null : $reminderAt;

/* ================== UPDATE ================== */
if ($noteId > 0) {
    $sql = "
        UPDATE Notes
        SET Title      = ?,
            Content    = ?,
            IsBold     = ?,
            Color      = ?,
            ReminderAt = ?,
            UpdatedAt  = SYSDATETIME()
        WHERE NoteId = ? AND UserId = ?
    ";

    $params = [
        $title,
        $content,
        $isBold,
        ($color === '' ? null : $color),
        $reminderParam,
        $noteId,
        $userId
    ];

    $stmt = sqlsrv_query($conn, $sql, $params);

    if ($stmt === false) {
        http_response_code(500);
        echo json_encode([
            "success" => false,
            "message" => "Lỗi khi cập nhật ghi chú",
            "error"   => sqlsrv_errors()
        ], JSON_UNESCAPED_UNICODE);
        exit;
    }

    echo json_encode([
        "success"   => true,
        "message"   => "Đã cập nhật ghi chú",
        "note_id"   => $noteId
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

/* ================== INSERT (tạo mới) ================== */

$sqlInsert = "
    INSERT INTO Notes (UserId, Title, Content, IsBold, Color, ReminderAt, CreatedAt, UpdatedAt)
    VALUES (?, ?, ?, ?, ?, ?, SYSDATETIME(), SYSDATETIME())
";
$paramsInsert = [
    $userId,
    $title,
    $content,
    $isBold,
    ($color === '' ? null : $color),
    $reminderParam
];

$stmt = sqlsrv_query($conn, $sqlInsert, $paramsInsert);

if ($stmt === false) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Lỗi khi tạo ghi chú",
        "error"   => sqlsrv_errors()
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

// lấy NoteId mới vừa insert
$stmtId = sqlsrv_query($conn, "SELECT SCOPE_IDENTITY() AS NewId");
$newId  = null;
if ($stmtId && sqlsrv_fetch($stmtId)) {
    $newId = sqlsrv_get_field($stmtId, 0);
}

echo json_encode([
    "success" => true,
    "message" => "Đã tạo ghi chú",
    "note_id" => $newId
], JSON_UNESCAPED_UNICODE);
