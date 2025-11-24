<?php
header('Content-Type: application/json');
include 'config.php';

// Get JSON input
$input = json_decode(file_get_contents('php://input'), true);

if (!$input) {
    echo json_encode(["success" => false, "message" => "Invalid JSON input"]);
    exit;
}

$sale_id = $input['sale_id'] ?? null;

if (!$sale_id) {
    echo json_encode(["success" => false, "message" => "Sale ID is required"]);
    exit;
}

$conn->begin_transaction();

try {
    // First, get all sale items to restore stock
    $stmt = $conn->prepare("SELECT recipe_id, packets_sold FROM sale_items WHERE sale_id = ?");
    $stmt->bind_param("i", $sale_id);
    $stmt->execute();
    $result = $stmt->get_result();
    
    $sale_items = [];
    while ($row = $result->fetch_assoc()) {
        $sale_items[] = $row;
    }
    $stmt->close();
    
    if (empty($sale_items)) {
        throw new Exception("Sale not found or already deleted");
    }
    
    // Restore stock for each recipe
    $updated_recipes = [];
    foreach ($sale_items as $item) {
        $recipe_id = $item['recipe_id'];
        $packets_sold = $item['packets_sold'];
        
        // Add packets back to inventory
        $stmt = $conn->prepare("UPDATE recipes SET packets_available = packets_available + ? WHERE id = ?");
        $stmt->bind_param("ii", $packets_sold, $recipe_id);
        $stmt->execute();
        $stmt->close();
        
        // Get updated packet count
        $stmt = $conn->prepare("SELECT packets_available FROM recipes WHERE id = ?");
        $stmt->bind_param("i", $recipe_id);
        $stmt->execute();
        $res = $stmt->get_result();
        if ($row = $res->fetch_assoc()) {
            $updated_recipes[] = [
                "id" => $recipe_id,
                "packets_available" => (int)$row['packets_available']
            ];
        }
        $stmt->close();
    }
    
    // Delete from debts table (if exists) - foreign key will handle this with CASCADE
    // But we'll do it explicitly for clarity
    $stmt = $conn->prepare("DELETE FROM debts WHERE sale_id = ?");
    $stmt->bind_param("i", $sale_id);
    $stmt->execute();
    $stmt->close();
    
    // Delete from sale_items table
    $stmt = $conn->prepare("DELETE FROM sale_items WHERE sale_id = ?");
    $stmt->bind_param("i", $sale_id);
    $stmt->execute();
    $stmt->close();
    
    // Delete from sales table
    $stmt = $conn->prepare("DELETE FROM sales WHERE id = ?");
    $stmt->bind_param("i", $sale_id);
    $stmt->execute();
    $affected_rows = $stmt->affected_rows;
    $stmt->close();
    
    if ($affected_rows === 0) {
        throw new Exception("Sale not found");
    }
    
    $conn->commit();
    
    echo json_encode([
        "success" => true,
        "message" => "Sale deleted successfully",
        "data" => [
            "sale_id" => $sale_id,
            "updated_recipes" => $updated_recipes
        ]
    ]);
    
} catch (Exception $e) {
    $conn->rollback();
    echo json_encode(["success" => false, "message" => "Error: " . $e->getMessage()]);
}

$conn->close();
?>
