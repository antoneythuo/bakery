<?php
header('Content-Type: application/json');
include 'config.php';

// Get JSON input
$data = json_decode(file_get_contents("php://input"), true);

if (!$data) {
    echo json_encode(["success" => false, "message" => "Invalid input"]);
    exit;
}

// Extract main details
$name = $data['name'];
$packets_per_mixer = $data['packets_per_mixer'];
$cakes_per_packet = $data['cakes_per_packet'];
$selling_price = $data['selling_price'];
$ingredients = $data['ingredients']; // Array of {ingredient_id, quantity, unit, cost_per_unit}
$extra_costs = $data['extra_costs']; // Array of {cost_name, cost_amount}

// Validation
if (empty($name) || empty($packets_per_mixer) || empty($cakes_per_packet) || empty($selling_price)) {
    echo json_encode(["success" => false, "message" => "Missing required fields"]);
    exit;
}

// Start transaction
$conn->begin_transaction();

try {
    // 1. Calculate Costs
    $total_ingredient_cost = 0;
    foreach ($ingredients as $ing) {
        $total_ingredient_cost += ($ing['quantity'] * $ing['cost_per_unit']);
    }

    $total_extra_cost = 0;
    foreach ($extra_costs as $cost) {
        $total_extra_cost += $cost['cost_amount'];
    }

    $total_cost_per_mixer = $total_ingredient_cost + $total_extra_cost;
    $cost_per_packet = $total_cost_per_mixer / $packets_per_mixer;
    $profit_per_packet = $selling_price - $cost_per_packet;

    // 2. Insert into recipes table
    $stmt = $conn->prepare("INSERT INTO recipes (name, packets_per_mixer, cakes_per_packet, selling_price, cost_per_packet, profit_per_packet) VALUES (?, ?, ?, ?, ?, ?)");
    $stmt->bind_param("sddddd", $name, $packets_per_mixer, $cakes_per_packet, $selling_price, $cost_per_packet, $profit_per_packet);
    
    if (!$stmt->execute()) {
        throw new Exception("Error creating recipe: " . $stmt->error);
    }
    $recipe_id = $stmt->insert_id;
    $stmt->close();

    // 3. Insert ingredients
    $stmt_ing = $conn->prepare("INSERT INTO recipe_ingredients (recipe_id, ingredient_id, quantity, unit, cost_per_unit) VALUES (?, ?, ?, ?, ?)");
    foreach ($ingredients as $ing) {
        $stmt_ing->bind_param("iiddd", $recipe_id, $ing['ingredient_id'], $ing['quantity'], $ing['unit'], $ing['cost_per_unit']);
        if (!$stmt_ing->execute()) {
            throw new Exception("Error adding ingredient: " . $stmt_ing->error);
        }
    }
    $stmt_ing->close();

    // 4. Insert extra costs
    $stmt_cost = $conn->prepare("INSERT INTO recipe_extra_costs (recipe_id, cost_name, cost_amount) VALUES (?, ?, ?)");
    foreach ($extra_costs as $cost) {
        $stmt_cost->bind_param("isd", $recipe_id, $cost['cost_name'], $cost['cost_amount']);
        if (!$stmt_cost->execute()) {
            throw new Exception("Error adding extra cost: " . $stmt_cost->error);
        }
    }
    $stmt_cost->close();

    // Commit transaction
    $conn->commit();

    echo json_encode([
        "success" => true, 
        "message" => "Recipe created successfully",
        "recipe_id" => $recipe_id,
        "cost_per_packet" => $cost_per_packet,
        "profit_per_packet" => $profit_per_packet
    ]);

} catch (Exception $e) {
    $conn->rollback();
    echo json_encode(["success" => false, "message" => $e->getMessage()]);
}

$conn->close();
?>
