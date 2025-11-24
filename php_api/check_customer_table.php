<?php
require_once 'config.php';

echo "=== Checking actual table names ===\n\n";

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    die("Connection failed: " . $conn->connect_error);
}

// Check both singular and plural
$tables_to_check = ['customer', 'customers'];

foreach ($tables_to_check as $table) {
    $result = $conn->query("SHOW TABLES LIKE '$table'");
    if ($result->num_rows > 0) {
        echo "✓ Table '$table' EXISTS\n";
        
        // Show primary key
        $result = $conn->query("SHOW KEYS FROM $table WHERE Key_name = 'PRIMARY'");
        if ($row = $result->fetch_assoc()) {
            echo "  Primary Key: {$row['Column_name']} ({$row['Column_type']})\n";
        }
        
        // Show engine
        $result = $conn->query("SHOW TABLE STATUS WHERE Name = '$table'");
        if ($row = $result->fetch_assoc()) {
            echo "  Engine: {$row['Engine']}\n";
        }
    } else {
        echo "✗ Table '$table' does not exist\n";
    }
}

$conn->close();
?>
