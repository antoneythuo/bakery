<?php
header('Content-Type: application/json');
include 'config.php';

$data = json_decode(file_get_contents("php://input"), true);

if (isset($data['id'])) {
    $id = $conn->real_escape_string($data['id']);
    
    // Build update query dynamically based on provided fields
    $updates = [];
    
    if (isset($data['name'])) {
        $name = $conn->real_escape_string($data['name']);
        $updates[] = "name='$name'";
    }
    
    if (isset($data['unit'])) {
        $unit = $conn->real_escape_string($data['unit']);
        $updates[] = "unit='$unit'";
    }
    
    if (isset($data['cost_per_unit'])) {
        $cost_per_unit = $conn->real_escape_string($data['cost_per_unit']);
        $updates[] = "cost_per_unit='$cost_per_unit'";
    }
    
    if (isset($data['category_id'])) {
        $category_id = $conn->real_escape_string($data['category_id']);
        $updates[] = "category_id='$category_id'";
    }

    if (isset($data['add_stock'])) {
        $add_stock = $conn->real_escape_string($data['add_stock']);
        $updates[] = "stock = stock + $add_stock";
    }

    if (empty($updates)) {
        echo json_encode(["success" => false, "message" => "No fields to update"]);
        exit();
    }

    $sql = "UPDATE ingredients SET " . implode(", ", $updates) . " WHERE id='$id'";

    if ($conn->query($sql) === TRUE) {
        echo json_encode(["success" => true, "message" => "Ingredient updated successfully"]);
    } else {
        echo json_encode(["success" => false, "message" => "Error: " . $conn->error]);
    }
} else {
    echo json_encode(["success" => false, "message" => "Invalid input"]);
}

$conn->close();
?>
