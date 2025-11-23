<?php
header('Content-Type: application/json');
include 'config.php';

$sql = "SELECT i.*, c.category_name 
        FROM ingredients i 
        LEFT JOIN categories c ON i.category_id = c.id 
        ORDER BY i.created_at DESC";
$result = $conn->query($sql);

$ingredients = [];

if ($result->num_rows > 0) {
    while($row = $result->fetch_assoc()) {
        $ingredients[] = $row;
    }
}

echo json_encode(["success" => true, "data" => $ingredients]);

$conn->close();
?>
