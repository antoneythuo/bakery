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

// Combine payments from 'sales' (fully paid at time of sale) and 'debt_payments'
// We use UNION ALL to combine the results
$sql = "
    SELECT 
        'SALE' as type,
        id as reference_id,
        total_amount as amount,
        sale_date as date,
        created_at
    FROM sales 
    WHERE customer_id = ? AND status = 'PAID' AND total_amount > 0

    UNION ALL

    SELECT 
        'DEBT_PAYMENT' as type,
        id as reference_id,
        paid_amount as amount,
        payment_date as date,
        created_at
    FROM debt_payments 
    WHERE customer_id = ?

    ORDER BY date DESC, created_at DESC
";

$stmt = $conn->prepare($sql);
$stmt->bind_param("ii", $customer_id, $customer_id);
$stmt->execute();
$result = $stmt->get_result();

$history = [];
while ($row = $result->fetch_assoc()) {
    $history[] = [
        'type' => $row['type'],
        'reference_id' => $row['reference_id'],
        'amount' => floatval($row['amount']),
        'date' => $row['date']
    ];
}

$stmt->close();
$conn->close();

echo json_encode([
    'success' => true,
    'data' => $history
]);
?>
