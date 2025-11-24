<?php
require_once 'config.php';
header('Content-Type: application/json');

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    echo json_encode(['success' => false, 'message' => 'Database connection failed']);
    exit;
}

// Calculate total debt across all customers
$sql = "SELECT SUM(si.line_total - si.amount_paid) as total_debt
        FROM sale_items si
        JOIN sales s ON s.id = si.sale_id
        WHERE (si.line_total - si.amount_paid) > 0";
$result = $conn->query($sql);
$total_debt = 0.00;
if ($result && $row = $result->fetch_assoc()) {
    $total_debt = floatval($row['total_debt']);
}

// Get customers with outstanding debts
$sql = "SELECT 
            c.customer_id,
            c.customer_name as name,
            SUM(si.line_total - si.amount_paid) as total_due
        FROM customer c
        JOIN sales s ON s.customer_id = c.customer_id
        JOIN sale_items si ON si.sale_id = s.id
        WHERE (si.line_total - si.amount_paid) > 0
        GROUP BY c.customer_id, c.customer_name
        ORDER BY c.customer_name ASC";

$result = $conn->query($sql);
$customers = [];
if ($result) {
    while ($row = $result->fetch_assoc()) {
        $customers[] = [
            'customer_id' => intval($row['customer_id']),
            'name' => $row['name'],
            'total_due' => floatval($row['total_due'])
        ];
    }
}

$conn->close();

echo json_encode([
    'success' => true,
    'data' => [
        'total_debt' => $total_debt,
        'customers' => $customers
    ]
]);
?>
