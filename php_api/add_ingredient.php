<?php
header('Content-Type: application/json');
include 'config.php';

$data = json_decode(file_get_contents("php://input"), true);

if (isset($data['name']) && isset($data['unit']) && isset($data['cost_per_unit']) && isset($data['category_id'])) {
    $name = $conn->real_escape_string($data['name']);
    $stock = isset($data['stock']) ? $conn->real_escape_string($data['stock']) : 0;
    $unit = $conn->real_escape_string($data['unit']);
    $cost_per_unit = $conn->real_escape_string($data['cost_per_unit']);
    $min_stock = isset($data['min_stock']) ? $conn->real_escape_string($data['min_stock']) : 0;
    $category_id = $conn->real_escape_string($data['category_id']);

    $sql = "INSERT INTO ingredients (name, stock, unit, cost_per_unit, min_stock, category_id) 
            VALUES ('$name', '$stock', '$unit', '$cost_per_unit', '$min_stock', '$category_id')";

    if ($conn->query($sql) === TRUE) {
        echo json_encode(["success" => true, "message" => "Ingredient added successfully"]);
    } else {
        echo json_encode(["success" => false, "message" => "Error: " . $conn->error]);
    }
} else {
    echo json_encode(["success" => false, "message" => "Invalid input"]);
}

$conn->close();
?>
