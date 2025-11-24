<?php
require_once 'config.php';

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    die("Connection failed: " . $conn->connect_error);
}

// Sync packets_available from recipe_packets to recipes
$sql = "UPDATE recipes r 
        JOIN recipe_packets rp ON r.id = rp.recipe_id 
        SET r.packets_available = rp.packets_count";

if ($conn->query($sql) === TRUE) {
    echo "Synced packets successfully\n";
} else {
    echo "Error syncing packets: " . $conn->error . "\n";
}

$conn->close();
?>
