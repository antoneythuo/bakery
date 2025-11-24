<?php
require_once 'config.php';
header('Content-Type: application/json');

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    echo json_encode(['success' => false, 'message' => 'Database connection failed']);
    exit;
}

$customer_id = isset($_GET['customer_id']) ? intval($_GET['customer_id']) : 0;

if ($customer_id <= 0) {
    echo json_encode(['success' => false, 'message' => 'Invalid customer_id']);
    exit;
}

// Get all outstanding sale items for this customer
$sql = "SELECT 
            si.id as sale_item_id,
            si.sale_id,
            si.packets_sold,
            si.line_total,
            si.amount_paid,
            (si.line_total - si.amount_paid) as remaining_due,
            r.name as recipe_name,
            s.sale_date,
            s.notes
        FROM sale_items si
        JOIN sales s ON s.id = si.sale_id
        JOIN recipes r ON r.id = si.recipe_id
        WHERE s.customer_id = ?
          AND (si.line_total - si.amount_paid) > 0
        ORDER BY si.created_at ASC";

$stmt = $conn->prepare($sql);
$stmt->bind_param('i', $customer_id);
$stmt->execute();
$result = $stmt->get_result();

$debts = [];
if ($result) {
    while ($row = $result->fetch_assoc()) {
        $debts[] = [
            'sale_item_id' => intval($row['sale_item_id']),
            'sale_id' => intval($row['sale_id']),
            'recipe_name' => $row['recipe_name'],
            'packets_sold' => intval($row['packets_sold']),
            'line_total' => floatval($row['line_total']),
            'amount_paid' => floatval($row['amount_paid']),
            'remaining_due' => floatval($row['remaining_due']),
            'sale_date' => $row['sale_date'],
            'notes' => $row['notes']
        ];
    }
}

$stmt->close();
$conn->close();

echo json_encode([
    'success' => true,
    'data' => $debts
]);
?>
