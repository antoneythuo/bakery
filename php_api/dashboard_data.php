<?php
header('Content-Type: application/json');

require_once 'config.php';

// Fetch Inventory Count
$inventory_count = 0;

$sql = "SELECT COUNT(*) as count FROM ingredients";
$result = $conn->query($sql);
if ($result && $row = $result->fetch_assoc()) {
    $inventory_count = $row['count'];
}

// Fetch Production Count (Categories)
$production_count = 0;
$sql = "SELECT COUNT(*) as count FROM categories";
$result = $conn->query($sql);
if ($result && $row = $result->fetch_assoc()) {
    $production_count = $row['count'];
}



//Fetch Recipe Count

$recipe_count = 0;

$sql = "SELECT COUNT(*) as count FROM recipes";
$result = $conn->query($sql);
if ($result && $row = $result->fetch_assoc()) {
    $recipe_count = $row['count'];
}

// Mock data for others for now
$data = [
    "recipes" => $recipe_count,
    "inventory" => $inventory_count,
    "production" => $production_count,
    "packets" => 0,
    "customers" => 0,
    "sales" => 0,
    "reports" => 0
];

echo json_encode([
    "success" => true,
    "message" => "Data fetched successfully",
    "data" => $data
]);

$conn->close();
?>
