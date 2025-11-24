<?php
require_once 'config.php';

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    die("Connection failed: " . $conn->connect_error);
}

echo "=== Starting Debts Module Database Migration ===\n";
echo "Using database: $dbname\n\n";

// 1. Alter sale_items to add amount_paid
echo "1. Checking sale_items.amount_paid column...\n";
$sql = "SHOW COLUMNS FROM sale_items LIKE 'amount_paid'";
$result = $conn->query($sql);
if ($result->num_rows == 0) {
    $sql = "ALTER TABLE sale_items ADD COLUMN amount_paid DECIMAL(14,2) NOT NULL DEFAULT 0.00 AFTER line_profit";
    if ($conn->query($sql) === TRUE) {
        echo "   ✓ Added amount_paid to sale_items\n";
    } else {
        echo "   ✗ Error adding amount_paid: " . $conn->error . "\n";
    }
} else {
    echo "   ✓ amount_paid already exists in sale_items\n";
}

// 2. Drop and recreate debts table with correct structure
echo "\n2. Updating debts table...\n";
$sql = "DROP TABLE IF EXISTS debts";
if ($conn->query($sql) === TRUE) {
    echo "   ✓ Dropped existing debts table (if any)\n";
    
    $sql = "CREATE TABLE debts (
        id INT AUTO_INCREMENT PRIMARY KEY,
        sale_id INT NOT NULL,
        customer_id INT NOT NULL,
        amount_due DECIMAL(14,2) NOT NULL,
        status ENUM('UNPAID','PARTIAL','PAID') DEFAULT 'UNPAID',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        INDEX idx_sale_id (sale_id),
        INDEX idx_customer_id (customer_id),
        FOREIGN KEY (sale_id) REFERENCES sales(id) ON DELETE CASCADE,
        FOREIGN KEY (customer_id) REFERENCES customer(customer_id) ON DELETE CASCADE
    ) ENGINE=InnoDB";
    
    if ($conn->query($sql) === TRUE) {
        echo "   ✓ Created debts table with PARTIAL status\n";
    } else {
        echo "   ✗ Error creating debts table: " . $conn->error . "\n";
    }
} else {
    echo "   ✗ Error dropping debts table: " . $conn->error . "\n";
}

// 3. Create debt_payments table
echo "\n3. Creating debt_payments table...\n";
$sql = "CREATE TABLE IF NOT EXISTS debt_payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    paid_amount DECIMAL(14,2) NOT NULL,
    payment_date DATE NOT NULL,
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_customer_id (customer_id),
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id) ON DELETE CASCADE
) ENGINE=InnoDB";

if ($conn->query($sql) === TRUE) {
    echo "   ✓ debt_payments table created/checked\n";
} else {
    echo "   ✗ Error creating debt_payments table: " . $conn->error . "\n";
}

// 4. Create sale_item_payments table
echo "\n4. Creating sale_item_payments table...\n";
$sql = "CREATE TABLE IF NOT EXISTS sale_item_payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    payment_id INT NOT NULL,
    sale_item_id INT NOT NULL,
    allocated_amount DECIMAL(14,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_payment_id (payment_id),
    INDEX idx_sale_item_id (sale_item_id),
    FOREIGN KEY (payment_id) REFERENCES debt_payments(id) ON DELETE CASCADE,
    FOREIGN KEY (sale_item_id) REFERENCES sale_items(id) ON DELETE CASCADE
) ENGINE=InnoDB";

if ($conn->query($sql) === TRUE) {
    echo "   ✓ sale_item_payments table created/checked\n";
} else {
    echo "   ✗ Error creating sale_item_payments table: " . $conn->error . "\n";
}

// 5. Create customer_credits table
echo "\n5. Creating customer_credits table...\n";
$sql = "CREATE TABLE IF NOT EXISTS customer_credits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    amount DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_customer_id (customer_id),
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id) ON DELETE CASCADE
) ENGINE=InnoDB";

if ($conn->query($sql) === TRUE) {
    echo "   ✓ customer_credits table created/checked\n";
} else {
    echo "   ✗ Error creating customer_credits table: " . $conn->error . "\n";
}

echo "\n=== Migration Complete! ===\n";
$conn->close();
?>
