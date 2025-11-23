<?php
header('Content-Type: application/json');
include 'config.php';

$sql = "SELECT * FROM categories ORDER BY created_at DESC";
$result = $conn->query($sql);

$categories = [];

if ($result->num_rows > 0) {
    while($row = $result->fetch_assoc()) {
        $categories[] = $row;
    }
}

echo json_encode(["success" => true, "data" => $categories]);

$conn->close();
?>
