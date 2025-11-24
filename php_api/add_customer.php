<?php
header('Content-Type: application/json');
include 'config.php';

$data = json_decode(file_get_contents("php://input"), true);

if (isset($data['customer_name']) && isset($data['selling_price'])) {
    $customer_name = $data['customer_name'];
    $selling_price = $data['selling_price'];

    if (empty($customer_name) || !is_numeric($selling_price)) {
        echo json_encode(["success" => false, "message" => "Invalid input"]);
        exit();
    }

    $stmt = $conn->prepare("INSERT INTO customer (customer_name, selling_price) VALUES (?, ?)");
    $stmt->bind_param("sd", $customer_name, $selling_price);

    if ($stmt->execute()) {
        echo json_encode(["success" => true, "message" => "Customer added successfully"]);
    } else {
        echo json_encode(["success" => false, "message" => "Error: " . $stmt->error]);
    }

    $stmt->close();
} else {
    echo json_encode(["success" => false, "message" => "Missing required fields"]);
}

$conn->close();
?>
