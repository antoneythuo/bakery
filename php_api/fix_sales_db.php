<?php
require_once 'config.php';

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    die("Connection failed: " . $conn->connect_error);
}

// 1. Drop incorrect FKs
$tables = ['sales', 'debts'];
foreach ($tables as $table) {
    // Find FK name
    $sql = "SELECT CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE 
            WHERE TABLE_NAME = '$table' AND COLUMN_NAME = 'customer_id' AND TABLE_SCHEMA = '$dbname'";
    $result = $conn->query($sql);
    if ($result->num_rows > 0) {
        while($row = $result->fetch_assoc()) {
            $fk_name = $row['CONSTRAINT_NAME'];
            $conn->query("ALTER TABLE $table DROP FOREIGN KEY $fk_name");
            echo "Dropped FK $fk_name from $table\n";
        }
    }
}

// 2. Add correct FKs referencing 'customer' table
$conn->query("ALTER TABLE sales ADD CONSTRAINT fk_sales_customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id) ON DELETE SET NULL");
echo "Added FK to sales referencing customer(customer_id)\n";

$conn->query("ALTER TABLE debts ADD CONSTRAINT fk_debts_customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id) ON DELETE CASCADE");
echo "Added FK to debts referencing customer(customer_id)\n";

// 3. Drop redundant 'customers' table if empty or just drop it as we use 'customer'
$conn->query("DROP TABLE IF EXISTS customers");
echo "Dropped redundant customers table\n";

$conn->close();
?>
