<?php
require_once 'config.php';
header('Content-Type: application/json');

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    echo json_encode(['success' => false, 'message' => 'Database connection failed']);
    exit;
}

// Get parameters
$start_date = isset($_GET['start_date']) ? $_GET['start_date'] : '';
$end_date = isset($_GET['end_date']) ? $_GET['end_date'] : '';
$recipe_id = isset($_GET['recipe_id']) && $_GET['recipe_id'] !== '' && $_GET['recipe_id'] !== 'all' ? intval($_GET['recipe_id']) : null;
$customer_id = isset($_GET['customer_id']) && $_GET['customer_id'] !== '' && $_GET['customer_id'] !== 'all' ? intval($_GET['customer_id']) : null;

// Validate required parameters
if (empty($start_date) || empty($end_date)) {
    echo json_encode(['success' => false, 'message' => 'start_date and end_date are required']);
    exit;
}

// Build the query with filters
$sql = "SELECT 
            si.id as sale_item_id,
            s.id as sale_id,
            s.sale_date,
            s.status as sale_status,
            c.customer_name,
            r.name as recipe_name,
            si.packets_sold,
            si.selling_price_per_packet,
            si.cost_price_per_packet,
            si.profit_per_packet,
            si.line_total,
            si.line_profit
        FROM sale_items si
        JOIN sales s ON s.id = si.sale_id
        LEFT JOIN customer c ON c.customer_id = s.customer_id
        JOIN recipes r ON r.id = si.recipe_id
        WHERE s.sale_date BETWEEN ? AND ? AND s.status = 'PAID'";

$params = [$start_date, $end_date];
$types = 'ss';

// Add recipe filter if specified
if ($recipe_id !== null) {
    $sql .= " AND si.recipe_id = ?";
    $params[] = $recipe_id;
    $types .= 'i';
}

// Add customer filter if specified
if ($customer_id !== null) {
    $sql .= " AND s.customer_id = ?";
    $params[] = $customer_id;
    $types .= 'i';
}

$sql .= " ORDER BY s.sale_date DESC, s.id DESC";

$stmt = $conn->prepare($sql);
$stmt->bind_param($types, ...$params);
$stmt->execute();
$result = $stmt->get_result();

$sales = [];
$total_sales = 0;
$total_profit = 0;
$total_items = 0;

while ($row = $result->fetch_assoc()) {
    $sales[] = [
        'sale_item_id' => intval($row['sale_item_id']),
        'sale_id' => intval($row['sale_id']),
        'sale_date' => $row['sale_date'],
        'sale_status' => $row['sale_status'],
        'customer_name' => $row['customer_name'] ?? 'Walk-in Customer',
        'recipe_name' => $row['recipe_name'],
        'packets_sold' => intval($row['packets_sold']),
        'selling_price' => floatval($row['selling_price_per_packet']),
        'cost_price' => floatval($row['cost_price_per_packet']),
        'profit_per_packet' => floatval($row['profit_per_packet']),
        'line_total' => floatval($row['line_total']),
        'line_profit' => floatval($row['line_profit'])
    ];
    
    $total_sales += floatval($row['line_total']);
    $total_profit += floatval($row['line_profit']);
    $total_items++;
}

$stmt->close();
$conn->close();

echo json_encode([
    'success' => true,
    'data' => [
        'summary' => [
            'total_sales' => round($total_sales, 2),
            'total_profit' => round($total_profit, 2),
            'total_items' => $total_items
        ],
        'sales' => $sales
    ]
]);
?>
