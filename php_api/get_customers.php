<?php
header('Content-Type: application/json');
include 'config.php';

// Use 'customer' table but map fields to match both old and new requirements
$sql = "SELECT customer_id, customer_name, selling_price FROM customer ORDER BY created_at DESC";
$result = $conn->query($sql);

$customers = [];

if ($result->num_rows > 0) {
    while($row = $result->fetch_assoc()) {
        // Map to new spec while keeping old keys
        $customer = [
            "id" => (int)$row['customer_id'],
            "customer_id" => (int)$row['customer_id'], // Backward compat
            "name" => $row['customer_name'],
            "customer_name" => $row['customer_name'], // Backward compat
            "selling_price_per_packet" => (float)$row['selling_price'],
            "selling_price" => (float)$row['selling_price'] // Backward compat
        ];
        $customers[] = $customer;
    }
}

echo json_encode(["success" => true, "data" => $customers]);

$conn->close();
?>
