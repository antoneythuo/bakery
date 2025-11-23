<?php
header('Content-Type: application/json');
include 'config.php';

if (!isset($_GET['recipe_id'])) {
    echo json_encode(["success" => false, "message" => "Recipe ID is required"]);
    exit;
}

$recipe_id = $_GET['recipe_id'];

// 1. Get Recipe Details
$sql = "SELECT * FROM recipes WHERE id = ?";
$stmt = $conn->prepare($sql);
$stmt->bind_param("i", $recipe_id);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows == 0) {
    echo json_encode(["success" => false, "message" => "Recipe not found"]);
    exit;
}

$recipe = $result->fetch_assoc();
$stmt->close();

// 2. Get Ingredients
$sql_ing = "SELECT ri.*, i.name as ingredient_name, i.unit as ingredient_base_unit 
            FROM recipe_ingredients ri 
            JOIN ingredients i ON ri.ingredient_id = i.id 
            WHERE ri.recipe_id = ?";
$stmt_ing = $conn->prepare($sql_ing);
$stmt_ing->bind_param("i", $recipe_id);
$stmt_ing->execute();
$result_ing = $stmt_ing->get_result();

$ingredients = [];
while ($row = $result_ing->fetch_assoc()) {
    $ingredients[] = $row;
}
$stmt_ing->close();

// 3. Get Extra Costs
$sql_cost = "SELECT * FROM recipe_extra_costs WHERE recipe_id = ?";
$stmt_cost = $conn->prepare($sql_cost);
$stmt_cost->bind_param("i", $recipe_id);
$stmt_cost->execute();
$result_cost = $stmt_cost->get_result();

$extra_costs = [];
while ($row = $result_cost->fetch_assoc()) {
    $extra_costs[] = $row;
}
$stmt_cost->close();

echo json_encode([
    "success" => true,
    "data" => [
        "recipe" => $recipe,
        "ingredients" => $ingredients,
        "extra_costs" => $extra_costs
    ]
]);

$conn->close();
?>
