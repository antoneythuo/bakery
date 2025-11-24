<?php
require_once 'config.php';
header('Content-Type: application/json');

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    echo json_encode(['success' => false, 'message' => 'Database connection failed']);
    exit;
}

// Get all recipes
$sql_recipes = "SELECT id, name FROM recipes ORDER BY name ASC";
$result_recipes = $conn->query($sql_recipes);
$recipes = [];
while ($row = $result_recipes->fetch_assoc()) {
    $recipes[] = [
        'id' => intval($row['id']),
        'name' => $row['name']
    ];
}

// Get all customers
$sql_customers = "SELECT customer_id, customer_name FROM customer ORDER BY customer_name ASC";
$result_customers = $conn->query($sql_customers);
$customers = [];
while ($row = $result_customers->fetch_assoc()) {
    $customers[] = [
        'customer_id' => intval($row['customer_id']),
        'name' => $row['customer_name']
    ];
}

$conn->close();

echo json_encode([
    'success' => true,
    'data' => [
        'recipes' => $recipes,
        'customers' => $customers
    ]
]);
?>
