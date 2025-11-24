<?php
require_once 'config.php';

// Create connection
$conn = new mysqli($servername, $username, $password, $dbname);
// Check connection
if ($conn->connect_error) {
    die("Connection failed: " . $conn->connect_error);
}

$sql_statements = [
    "CREATE TABLE IF NOT EXISTS customers (
        id INT AUTO_INCREMENT PRIMARY KEY,
        name VARCHAR(255) NOT NULL,
        selling_price_per_packet DECIMAL(12,2) NOT NULL,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    )",
    "CREATE TABLE IF NOT EXISTS sales (
        id INT AUTO_INCREMENT PRIMARY KEY,
        sale_date DATE NOT NULL,
        customer_id INT NULL,
        total_amount DECIMAL(14,2) NOT NULL,
        total_profit DECIMAL(14,2) NOT NULL,
        status ENUM('PAID','PENDING') NOT NULL DEFAULT 'PENDING',
        notes TEXT NULL,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE SET NULL
    )",
    "CREATE TABLE IF NOT EXISTS sale_items (
        id INT AUTO_INCREMENT PRIMARY KEY,
        sale_id INT NOT NULL,
        recipe_id INT NOT NULL,
        packets_sold INT NOT NULL,
        selling_price_per_packet DECIMAL(12,2) NOT NULL,
        cost_price_per_packet DECIMAL(12,4) NOT NULL,
        profit_per_packet DECIMAL(12,4) NOT NULL,
        line_total DECIMAL(14,2) NOT NULL,
        line_profit DECIMAL(14,2) NOT NULL,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (sale_id) REFERENCES sales(id) ON DELETE CASCADE,
        FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE
    )",
    "CREATE TABLE IF NOT EXISTS debts (
        id INT AUTO_INCREMENT PRIMARY KEY,
        sale_id INT NOT NULL,
        customer_id INT NOT NULL,
        amount_due DECIMAL(14,2) NOT NULL,
        status ENUM('UNPAID','PAID') DEFAULT 'UNPAID',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (sale_id) REFERENCES sales(id) ON DELETE CASCADE,
        FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
    )"
];

foreach ($sql_statements as $sql) {
    if ($conn->query($sql) === TRUE) {
        echo "Table created/checked successfully\n";
    } else {
        echo "Error creating table: " . $conn->error . "\n";
    }
}

// Check recipes table columns
$columns_to_add = [
    'cost_per_packet' => "DECIMAL(12,4) NOT NULL DEFAULT 0",
    'selling_price_per_packet' => "DECIMAL(12,2) NULL",
    'packets_available' => "INT DEFAULT 0"
];

foreach ($columns_to_add as $col => $def) {
    $result = $conn->query("SHOW COLUMNS FROM recipes LIKE '$col'");
    if ($result->num_rows == 0) {
        if ($conn->query("ALTER TABLE recipes ADD COLUMN $col $def") === TRUE) {
            echo "Added $col to recipes\n";
        } else {
            echo "Error adding $col: " . $conn->error . "\n";
        }
    } else {
        echo "Column $col already exists in recipes\n";
    }
}

$conn->close();
?>
