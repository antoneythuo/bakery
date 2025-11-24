<?php
header('Content-Type: application/json');
include 'config.php';

// Get JSON input
$input = json_decode(file_get_contents('php://input'), true);

if (!$input) {
    echo json_encode(["success" => false, "message" => "Invalid JSON input"]);
    exit;
}

$sale_date = $input['sale_date'] ?? date('Y-m-d');
$customer_id = $input['customer_id'] ?? null;
$items = $input['items'] ?? [];
$payment_received = $input['payment_received'] ?? false;
$notes = $input['notes'] ?? '';

if (empty($items)) {
    echo json_encode(["success" => false, "message" => "No items in sale"]);
    exit;
}

$conn->begin_transaction();

try {
    $total_amount = 0;
    $total_profit = 0;

    // First pass: Calculate totals and validate stock
    foreach ($items as $item) {
        $recipe_id = $item['recipe_id'];
        $packets_sold = $item['packets_sold'];
        
        // Check stock (Always validate)
        $stock_sql = "SELECT packets_available FROM recipes WHERE id = ? FOR UPDATE";
        $stmt = $conn->prepare($stock_sql);
        $stmt->bind_param("i", $recipe_id);
        $stmt->execute();
        $res = $stmt->get_result();
        if ($row = $res->fetch_assoc()) {
            if ($row['packets_available'] < $packets_sold) {
                throw new Exception("Not enough packets available for recipe ID $recipe_id");
            }
        } else {
            throw new Exception("Recipe ID $recipe_id not found");
        }
        $stmt->close();

        $selling_price = $item['selling_price_per_packet'];
        $cost_price = $item['cost_price_per_packet'];
        
        $line_total = $packets_sold * $selling_price;
        $profit_per_packet = $selling_price - $cost_price;
        $line_profit = $packets_sold * $profit_per_packet;

        $total_amount += $line_total;
        $total_profit += $line_profit;
    }

    // Insert Sale
    $status = $payment_received ? 'PAID' : 'PENDING';
    $stmt = $conn->prepare("INSERT INTO sales (sale_date, customer_id, total_amount, total_profit, status, notes) VALUES (?, ?, ?, ?, ?, ?)");
    $stmt->bind_param("siddss", $sale_date, $customer_id, $total_amount, $total_profit, $status, $notes);
    $stmt->execute();
    $sale_id = $conn->insert_id;
    $stmt->close();

    // Insert Items and Update Stock
    $updated_recipes = [];
    
    foreach ($items as $item) {
        $recipe_id = $item['recipe_id'];
        $packets_sold = $item['packets_sold'];
        $selling_price = $item['selling_price_per_packet'];
        $cost_price = $item['cost_price_per_packet'];
        
        $profit_per_packet = $selling_price - $cost_price;
        $line_total = $packets_sold * $selling_price;
        $line_profit = $packets_sold * $profit_per_packet;

        $stmt = $conn->prepare("INSERT INTO sale_items (sale_id, recipe_id, packets_sold, selling_price_per_packet, cost_price_per_packet, profit_per_packet, line_total, line_profit) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
        $stmt->bind_param("iiiddddd", $sale_id, $recipe_id, $packets_sold, $selling_price, $cost_price, $profit_per_packet, $line_total, $line_profit);
        $stmt->execute();
        $stmt->close();

        // Always decrement stock
        $update_sql = "UPDATE recipes SET packets_available = packets_available - ? WHERE id = ?";
        $stmt = $conn->prepare($update_sql);
        $stmt->bind_param("ii", $packets_sold, $recipe_id);
        $stmt->execute();
        $stmt->close();
        
        // Get updated count
        $res = $conn->query("SELECT packets_available FROM recipes WHERE id = $recipe_id");
        $row = $res->fetch_assoc();
        $updated_recipes[] = ["id" => $recipe_id, "packets_available" => (int)$row['packets_available']];
    }

    // Create Debt if not paid
    if (!$payment_received) {
        $stmt = $conn->prepare("INSERT INTO debts (sale_id, customer_id, amount_due, status) VALUES (?, ?, ?, 'UNPAID')");
        $stmt->bind_param("iid", $sale_id, $customer_id, $total_amount);
        $stmt->execute();
        $stmt->close();
    } else {
        // Record Payment in payments table
        $customer_name = "Walk-in Customer";
        if ($customer_id) {
            $stmt = $conn->prepare("SELECT customer_name FROM customer WHERE customer_id = ?");
            $stmt->bind_param("i", $customer_id);
            $stmt->execute();
            $res = $stmt->get_result();
            if ($row = $res->fetch_assoc()) {
                $customer_name = $row['customer_name'];
            }
            $stmt->close();
        }

        $payment_date = $sale_date;
        $payment_time = date('H:i:s');
        $payment_type = 'SALE';

        $stmt = $conn->prepare("INSERT INTO payments (customer_name, amount, payment_date, payment_time, type) VALUES (?, ?, ?, ?, ?)");
        $stmt->bind_param("sdsss", $customer_name, $total_amount, $payment_date, $payment_time, $payment_type);
        $stmt->execute();
        $stmt->close();
    }

    $conn->commit();

    echo json_encode([
        "success" => true,
        "message" => "Sale logged successfully",
        "data" => [
            "sale_id" => $sale_id,
            "status" => $status,
            "total_amount" => $total_amount,
            "total_profit" => $total_profit,
            "updated_recipes" => $updated_recipes
        ]
    ]);

} catch (Exception $e) {
    $conn->rollback();
    echo json_encode(["success" => false, "message" => "Error: " . $e->getMessage()]);
}

$conn->close();
?>
