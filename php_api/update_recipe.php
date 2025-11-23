<?php
header('Content-Type: application/json');
include 'config.php';

// Get JSON input
$data = json_decode(file_get_contents("php://input"), true);

if (!$data || !isset($data['recipe_id'])) {
    echo json_encode(["success" => false, "message" => "Invalid input"]);
    exit;
}

$recipe_id = $data['recipe_id'];
$name = $data['name'];
$packets_per_mixer = $data['packets_per_mixer'];
$cakes_per_packet = $data['cakes_per_packet'];
$selling_price = $data['selling_price_per_packet'];
$ingredients = $data['ingredients'];
$extra_costs = $data['extra_costs'];
$deleted_ingredient_ids = isset($data['deleted_ingredient_ids']) ? $data['deleted_ingredient_ids'] : [];
$deleted_extra_cost_ids = isset($data['deleted_extra_cost_ids']) ? $data['deleted_extra_cost_ids'] : [];

$conn->begin_transaction();

try {
    // 1. Update Recipe Main Details (excluding calculated fields for now)
    $stmt = $conn->prepare("UPDATE recipes SET name=?, packets_per_mixer=?, cakes_per_packet=?, selling_price=? WHERE id=?");
    $stmt->bind_param("sdddi", $name, $packets_per_mixer, $cakes_per_packet, $selling_price, $recipe_id);
    if (!$stmt->execute()) throw new Exception("Error updating recipe: " . $stmt->error);
    $stmt->close();

    // 2. Handle Ingredients
    // Delete removed ingredients
    if (!empty($deleted_ingredient_ids)) {
        $ids_str = implode(',', array_map('intval', $deleted_ingredient_ids));
        $conn->query("DELETE FROM recipe_ingredients WHERE id IN ($ids_str) AND recipe_id = $recipe_id");
    }

    // Update/Insert ingredients
    $stmt_update_ing = $conn->prepare("UPDATE recipe_ingredients SET ingredient_id=?, quantity=?, unit=?, cost_per_unit=? WHERE id=? AND recipe_id=?");
    $stmt_insert_ing = $conn->prepare("INSERT INTO recipe_ingredients (recipe_id, ingredient_id, quantity, unit, cost_per_unit) VALUES (?, ?, ?, ?, ?)");

    foreach ($ingredients as $ing) {
        if (isset($ing['id']) && $ing['id'] > 0) {
            // Update
            $stmt_update_ing->bind_param("idddii", $ing['ingredient_id'], $ing['quantity'], $ing['unit'], $ing['cost_per_unit'], $ing['id'], $recipe_id);
            if (!$stmt_update_ing->execute()) throw new Exception("Error updating ingredient: " . $stmt_update_ing->error);
        } else {
            // Insert
            $stmt_insert_ing->bind_param("iiddd", $recipe_id, $ing['ingredient_id'], $ing['quantity'], $ing['unit'], $ing['cost_per_unit']);
            if (!$stmt_insert_ing->execute()) throw new Exception("Error inserting ingredient: " . $stmt_insert_ing->error);
        }
    }
    $stmt_update_ing->close();
    $stmt_insert_ing->close();

    // 3. Handle Extra Costs
    // Delete removed costs
    if (!empty($deleted_extra_cost_ids)) {
        $ids_str = implode(',', array_map('intval', $deleted_extra_cost_ids));
        $conn->query("DELETE FROM recipe_extra_costs WHERE id IN ($ids_str) AND recipe_id = $recipe_id");
    }

    // Update/Insert extra costs
    $stmt_update_cost = $conn->prepare("UPDATE recipe_extra_costs SET cost_name=?, cost_amount=? WHERE id=? AND recipe_id=?");
    $stmt_insert_cost = $conn->prepare("INSERT INTO recipe_extra_costs (recipe_id, cost_name, cost_amount) VALUES (?, ?, ?)");

    foreach ($extra_costs as $cost) {
        if (isset($cost['id']) && $cost['id'] > 0) {
            // Update
            $stmt_update_cost->bind_param("sdii", $cost['cost_name'], $cost['cost_amount'], $cost['id'], $recipe_id);
            if (!$stmt_update_cost->execute()) throw new Exception("Error updating extra cost: " . $stmt_update_cost->error);
        } else {
            // Insert
            $stmt_insert_cost->bind_param("isd", $recipe_id, $cost['cost_name'], $cost['cost_amount']);
            if (!$stmt_insert_cost->execute()) throw new Exception("Error inserting extra cost: " . $stmt_insert_cost->error);
        }
    }
    $stmt_update_cost->close();
    $stmt_insert_cost->close();

    // 4. Recalculate Totals
    // Fetch all current ingredients
    $result_ing = $conn->query("SELECT quantity, unit, cost_per_unit FROM recipe_ingredients WHERE recipe_id = $recipe_id");
    $total_ingredient_cost = 0;
    while ($row = $result_ing->fetch_assoc()) {
        // Assuming cost_per_unit is per unit specified. 
        // If unit conversion is needed (e.g. g to kg), it should be handled here or consistent with input.
        // For now, assuming simple multiplication as per previous logic.
        // The prompt mentioned: "qty_in_kg = (unit == 'g') ? quantity / 1000.0 : quantity"
        // Let's implement that safety check if cost is per kg.
        // However, the current DB schema stores cost_per_unit. 
        // If the user enters cost per kg, and unit is g, they should probably enter cost per g or we convert quantity.
        // The prompt says: "Multiply qty_in_kg * cost_per_unit if cost_per_unit is per kg."
        // I will assume cost_per_unit stored is "Cost per the unit selected" to keep it simple, OR follow the prompt strictly.
        // Prompt: "Standardize unit calculation: store costs per kg in DB. If a row is entered in grams, the app/server should convert grams→kg for cost calculation"
        
        $qty = $row['quantity'];
        if ($row['unit'] == 'g' || $row['unit'] == 'ml') {
            $qty = $qty / 1000.0;
        }
        $total_ingredient_cost += ($qty * $row['cost_per_unit']);
    }

    // Fetch all current extra costs
    $result_cost = $conn->query("SELECT cost_amount FROM recipe_extra_costs WHERE recipe_id = $recipe_id");
    $total_extra_cost = 0;
    while ($row = $result_cost->fetch_assoc()) {
        $total_extra_cost += $row['cost_amount'];
    }

    $total_cost_per_mixer = $total_ingredient_cost + $total_extra_cost;
    $cost_per_packet = ($packets_per_mixer > 0) ? ($total_cost_per_mixer / $packets_per_mixer) : 0;
    $profit_per_packet = $selling_price - $cost_per_packet;

    // Update calculated fields
    $stmt_final = $conn->prepare("UPDATE recipes SET cost_per_packet=?, profit_per_packet=? WHERE id=?");
    $stmt_final->bind_param("ddi", $cost_per_packet, $profit_per_packet, $recipe_id);
    if (!$stmt_final->execute()) throw new Exception("Error updating totals: " . $stmt_final->error);
    $stmt_final->close();

    $conn->commit();

    // Fetch updated recipe to return
    $result_recipe = $conn->query("SELECT * FROM recipes WHERE id = $recipe_id");
    $updated_recipe = $result_recipe->fetch_assoc();

    echo json_encode([
        "success" => true,
        "message" => "Recipe updated successfully",
        "data" => ["recipe" => $updated_recipe]
    ]);

} catch (Exception $e) {
    $conn->rollback();
    echo json_encode(["success" => false, "message" => $e->getMessage()]);
}

$conn->close();
?>
