<?php
echo "<h2>Testing Debts Module API Endpoints</h2>";
echo "<hr>";

// Test 1: get_debts_overview.php
echo "<h3>1. Testing get_debts_overview.php</h3>";
$url = "http://192.168.100.168/php_api/get_debts_overview.php";
$response = file_get_contents($url);
echo "<pre>" . htmlspecialchars($response) . "</pre>";
echo "<hr>";

// Test 2: get_customer_debts.php (need a customer_id)
echo "<h3>2. Testing get_customer_debts.php (customer_id=1)</h3>";
$url = "http://192.168.100.168/php_api/get_customer_debts.php?customer_id=1";
$response = @file_get_contents($url);
if ($response === false) {
    echo "<p style='color:red'>Error: Could not fetch data</p>";
} else {
    echo "<pre>" . htmlspecialchars($response) . "</pre>";
}
echo "<hr>";

// Test 3: get_payment_history.php (need a customer_id)
echo "<h3>3. Testing get_payment_history.php (customer_id=1)</h3>";
$url = "http://192.168.100.168/php_api/get_payment_history.php?customer_id=1";
$response = @file_get_contents($url);
if ($response === false) {
    echo "<p style='color:red'>Error: Could not fetch data</p>";
} else {
    echo "<pre>" . htmlspecialchars($response) . "</pre>";
}
echo "<hr>";

echo "<p><strong>Note:</strong> post_debt_payment.php requires POST request, test it via Android app or Postman</p>";
?>
