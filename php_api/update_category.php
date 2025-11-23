<?php
header('Content-Type: application/json');
include 'config.php';

$data = json_decode(file_get_contents("php://input"), true);

if (isset($data['id']) && isset($data['category_name'])) {
    $id = $conn->real_escape_string($data['id']);
    $category_name = $conn->real_escape_string($data['category_name']);

    $sql = "UPDATE categories SET category_name='$category_name' WHERE id='$id'";

    if ($conn->query($sql) === TRUE) {
        echo json_encode(["success" => true, "message" => "Category updated successfully"]);
    } else {
        echo json_encode(["success" => false, "message" => "Error: " . $conn->error]);
    }
} else {
    echo json_encode(["success" => false, "message" => "Invalid input"]);
}

$conn->close();
?>
