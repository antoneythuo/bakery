<?php
require_once 'config.php';
header('Content-Type: application/json');

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    echo json_encode(['success' => false, 'message' => 'Database connection failed']);
    exit;
}

// Get JSON input
$input = json_decode(file_get_contents('php://input'), true);

$customer_id = isset($input['customer_id']) ? intval($input['customer_id']) : 0;
$customer_name = isset($input['customer_name']) ? trim($input['customer_name']) : '';
$selling_price = isset($input['selling_price']) ? floatval($input['selling_price']) : 0.0;

if ($customer_id <= 0 || empty($customer_name)) {
    echo json_encode(['success' => false, 'message' => 'Invalid input']);
    exit;
}

$stmt = $conn->prepare("UPDATE customer SET customer_name = ?, selling_price = ? WHERE customer_id = ?");
$stmt->bind_param("sdi", $customer_name, $selling_price, $customer_id);

if ($stmt->execute()) {
    echo json_encode(['success' => true, 'message' => 'Customer updated successfully']);
} else {
    echo json_encode(['success' => false, 'message' => 'Error updating customer: ' . $conn->error]);
}

$stmt->close();
$conn->close();
?>
