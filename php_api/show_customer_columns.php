<?php
require_once 'config.php';

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    die("Connection failed: " . $conn->connect_error);
}

echo "=== Customer Table Structure ===\n\n";

$result = $conn->query("DESCRIBE customer");
while ($row = $result->fetch_assoc()) {
    echo "{$row['Field']}: {$row['Type']}\n";
}

$conn->close();
?>
