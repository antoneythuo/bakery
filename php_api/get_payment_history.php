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

// Get payment history with allocations
$sql = "SELECT 
            dp.id as payment_id,
            dp.paid_amount,
            dp.payment_date,
            dp.notes,
            dp.created_at,
            sip.sale_item_id,
            sip.allocated_amount,
            si.sale_id,
            r.name as recipe_name
        FROM debt_payments dp
        LEFT JOIN sale_item_payments sip ON sip.payment_id = dp.id
        LEFT JOIN sale_items si ON si.id = sip.sale_item_id
        LEFT JOIN recipes r ON r.id = si.recipe_id
        WHERE dp.customer_id = ?
        ORDER BY dp.created_at DESC, sip.id ASC";

$stmt = $conn->prepare($sql);
$stmt->bind_param('i', $customer_id);
$stmt->execute();
$result = $stmt->get_result();

$payments = [];
$current_payment = null;

while ($row = $result->fetch_assoc()) {
    $payment_id = intval($row['payment_id']);
    
    if ($current_payment === null || $current_payment['payment_id'] !== $payment_id) {
        if ($current_payment !== null) {
            $payments[] = $current_payment;
        }
        
        $current_payment = [
            'payment_id' => $payment_id,
            'paid_amount' => floatval($row['paid_amount']),
            'payment_date' => $row['payment_date'],
            'notes' => $row['notes'],
            'created_at' => $row['created_at'],
            'allocations' => []
        ];
    }
    
    if ($row['sale_item_id'] !== null) {
        $current_payment['allocations'][] = [
            'sale_item_id' => intval($row['sale_item_id']),
            'sale_id' => intval($row['sale_id']),
            'recipe_name' => $row['recipe_name'],
            'allocated_amount' => floatval($row['allocated_amount'])
        ];
    }
}

if ($current_payment !== null) {
    $payments[] = $current_payment;
}

$stmt->close();
$conn->close();

echo json_encode([
    'success' => true,
    'data' => $payments
]);
?>
