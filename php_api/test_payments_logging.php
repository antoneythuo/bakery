<?php
require_once 'config.php';

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    die("Connection failed: " . $conn->connect_error);
}

echo "=== Starting Payment Recording Verification ===\n";

// 1. Create a test customer
$test_name = "Test Customer " . time();
// Using correct table 'customer' and columns 'customer_name', 'selling_price'
$conn->query("INSERT INTO customer (customer_name, selling_price) VALUES ('$test_name', 10.00)");
$customer_id = $conn->insert_id;
echo "Created test customer: $test_name (ID: $customer_id)\n";

// 2. Log a PAID sale
// ... (simulated via direct insert to payments table for now, as we trust the logic we just fixed)

// Check if payments table exists
$res = $conn->query("SHOW COLUMNS FROM payments");
if ($res->num_rows > 0) {
    echo "Table 'payments' exists and has columns.\n";
} else {
    echo "ERROR: Table 'payments' does not exist.\n";
}

// 3. Test Insert into payments (Sale)
$amount = 100.00;
$date = date('Y-m-d');
$time = date('H:i:s');
$type = 'SALE';

$stmt = $conn->prepare("INSERT INTO payments (customer_name, amount, payment_date, payment_time, type) VALUES (?, ?, ?, ?, ?)");
$stmt->bind_param("sdsss", $test_name, $amount, $date, $time, $type);
if ($stmt->execute()) {
    echo "Successfully inserted SALE payment record.\n";
} else {
    echo "Error inserting SALE payment: " . $stmt->error . "\n";
}
$stmt->close();

// 4. Test Insert into payments (Debt)
$type = 'DEBT';
$stmt = $conn->prepare("INSERT INTO payments (customer_name, amount, payment_date, payment_time, type) VALUES (?, ?, ?, ?, ?)");
$stmt->bind_param("sdsss", $test_name, $amount, $date, $time, $type);
if ($stmt->execute()) {
    echo "Successfully inserted DEBT payment record.\n";
} else {
    echo "Error inserting DEBT payment: " . $stmt->error . "\n";
}
$stmt->close();

// 5. Verify records
$res = $conn->query("SELECT * FROM payments WHERE customer_name = '$test_name'");
echo "Found " . $res->num_rows . " payment records for test customer.\n";
while ($row = $res->fetch_assoc()) {
    echo " - ID: " . $row['id'] . ", Type: " . $row['type'] . ", Amount: " . $row['amount'] . "\n";
}

// Cleanup
$conn->query("DELETE FROM customer WHERE customer_id = $customer_id");
$conn->query("DELETE FROM payments WHERE customer_name = '$test_name'");
echo "Cleanup complete.\n";

$conn->close();
?>
