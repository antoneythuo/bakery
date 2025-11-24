<?php
$servername = "localhost";
$username = "root";
$password = "";

// Connect without selecting a database
$conn = new mysqli($servername, $username, $password);
if ($conn->connect_error) {
    die("Connection failed: " . $conn->connect_error);
}

echo "=== Checking databases for tables ===\n\n";

// List all databases
$result = $conn->query("SHOW DATABASES");
$databases = [];
while ($row = $result->fetch_assoc()) {
    $db = $row['Database'];
    if ($db != 'information_schema' && $db != 'mysql' && $db != 'performance_schema' && $db != 'sys') {
        $databases[] = $db;
    }
}

echo "Found databases: " . implode(", ", $databases) . "\n\n";

// Check each database for our tables
$tables_to_find = ['customers', 'sales', 'sale_items', 'recipes'];

foreach ($databases as $db) {
    echo "Database: $db\n";
    $conn->select_db($db);
    
    foreach ($tables_to_find as $table) {
        $result = $conn->query("SHOW TABLES LIKE '$table'");
        if ($result->num_rows > 0) {
            echo "  ✓ $table exists\n";
        }
    }
    echo "\n";
}

$conn->close();
?>
