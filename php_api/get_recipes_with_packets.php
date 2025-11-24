<?php
header('Content-Type: application/json');
include 'config.php';

// Get recipes with cost and packets
$sql = "SELECT id, name, cost_per_packet, packets_available, selling_price_per_packet FROM recipes ORDER BY name ASC";
$result = $conn->query($sql);

$recipes = [];

if ($result->num_rows > 0) {
    while($row = $result->fetch_assoc()) {
        $recipes[] = [
            "id" => (int)$row['id'],
            "name" => $row['name'],
            "cost_per_packet" => (float)$row['cost_per_packet'],
            "packets_available" => (int)$row['packets_available'],
            "selling_price_per_packet" => $row['selling_price_per_packet'] ? (float)$row['selling_price_per_packet'] : null
        ];
    }
}

echo json_encode(["success" => true, "data" => $recipes]);

$conn->close();
?>
