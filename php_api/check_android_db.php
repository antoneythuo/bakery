<?php
require_once 'config.php';

echo "=== Checking Database Structure ===\n";
echo "Database: $dbname\n\n";

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    die("Connection failed: " . $conn->connect_error);
}

// Check required tables
$required_tables = ['customers', 'sales', 'sale_items'];

foreach ($required_tables as $table) {
    $result = $conn->query("SHOW TABLES LIKE '$table'");
    if ($result->num_rows > 0) {
        echo "✓ Table '$table' exists\n";
        
        // Show table engine
        $result = $conn->query("SHOW TABLE STATUS WHERE Name = '$table'");
        if ($row = $result->fetch_assoc()) {
            echo "  Engine: {$row['Engine']}\n";
        }
        
        // Show structure
        $result = $conn->query("DESCRIBE $table");
        echo "  Columns:\n";
        while ($row = $result->fetch_assoc()) {
            echo "    - {$row['Field']}: {$row['Type']} {$row['Key']}\n";
        }
        echo "\n";
    } else {
        echo "✗ Table '$table' DOES NOT exist\n\n";
    }
}

$conn->close();
?>
