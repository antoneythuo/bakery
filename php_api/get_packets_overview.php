<?php
header("Content-Type: application/json");
require_once 'config.php';

$response = array("success" => false, "message" => "", "data" => null);

try {
    $conn = new mysqli(DB_HOST, DB_USER, DB_PASS, DB_NAME);

    if ($conn->connect_error) {
        throw new Exception("Connection failed: " . $conn->connect_error);
    }

    // Get all recipes and their packet counts
    // Left join ensures we get recipes even if they don't have an entry in recipe_packets yet (treated as 0)
    $sql = "SELECT r.id as recipe_id, r.name, COALESCE(rp.packets_count, 0) as packets_available 
            FROM recipes r 
            LEFT JOIN recipe_packets rp ON r.id = rp.recipe_id 
            ORDER BY r.name ASC";
            
    $result = $conn->query($sql);
    
    $recipes = array();
    $total_packets = 0;
    
    if ($result->num_rows > 0) {
        while($row = $result->fetch_assoc()) {
            $row['recipe_id'] = (int)$row['recipe_id'];
            $row['packets_available'] = (int)$row['packets_available'];
            $recipes[] = $row;
            $total_packets += $row['packets_available'];
        }
    }
    
    $response["success"] = true;
    $response["data"] = array(
        "total_packets" => $total_packets,
        "recipes" => $recipes
    );

    $conn->close();

} catch (Exception $e) {
    $response["message"] = $e->getMessage();
}

echo json_encode($response);
?>
