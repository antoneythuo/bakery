<?php
header('Content-Type: application/json');
include 'config.php';

$sql = "SELECT * FROM recipes ORDER BY created_at DESC";
$result = $conn->query($sql);

$recipes = [];

if ($result->num_rows > 0) {
    while($row = $result->fetch_assoc()) {
        $recipes[] = $row;
    }
}

echo json_encode(["success" => true, "data" => $recipes]);

$conn->close();
?>
