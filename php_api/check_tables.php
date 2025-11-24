<?php
require_once 'config.php';

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    die("Connection failed: " . $conn->connect_error);
}

echo "=== Checking existing tables ===\n\n";

// Check if sales table exists
$result = $conn->query("SHOW TABLES LIKE 'sales'");
if ($result->num_rows > 0) {
    echo "✓ sales table exists\n";
    
    // Show sales table structure
    $result = $conn->query("DESCRIBE sales");
    echo "\nsales table structure:\n";
    while ($row = $result->fetch_assoc()) {
        echo "  - {$row['Field']}: {$row['Type']}\n";
    }
} else {
    echo "✗ sales table does NOT exist\n";
}

// Check if sale_items table exists
$result = $conn->query("SHOW TABLES LIKE 'sale_items'");
if ($result->num_rows > 0) {
    echo "\n✓ sale_items table exists\n";
    
    // Show sale_items table structure
    $result = $conn->query("DESCRIBE sale_items");
    echo "\nsale_items table structure:\n";
    while ($row = $result->fetch_assoc()) {
        echo "  - {$row['Field']}: {$row['Type']}\n";
    }
} else {
    echo "\n✗ sale_items table does NOT exist\n";
}

// Check if customers table exists
$result = $conn->query("SHOW TABLES LIKE 'customers'");
if ($result->num_rows > 0) {
    echo "\n✓ customers table exists\n";
    
    // Show customers table structure
    $result = $conn->query("DESCRIBE customers");
    echo "\ncustomers table structure:\n";
    while ($row = $result->fetch_assoc()) {
        echo "  - {$row['Field']}: {$row['Type']}\n";
    }
} else {
    echo "\n✗ customers table does NOT exist\n";
}

// Check storage engine
$result = $conn->query("SHOW TABLE STATUS WHERE Name = 'sales'");
if ($row = $result->fetch_assoc()) {
    echo "\n\nsales table engine: {$row['Engine']}\n";
}

$result = $conn->query("SHOW TABLE STATUS WHERE Name = 'customers'");
if ($row = $result->fetch_assoc()) {
    echo "customers table engine: {$row['Engine']}\n";
}

$conn->close();
?>
