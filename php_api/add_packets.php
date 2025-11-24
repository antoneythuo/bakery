<?php
header("Content-Type: application/json");
require_once 'config.php';

$response = array("success" => false, "message" => "", "data" => null);

try {
    // Get POST data
    $data = json_decode(file_get_contents("php://input"), true);
    
    // Support form-data as well
    if (empty($data)) {
        $data = $_POST;
    }

    if (!isset($data['recipe_id']) || !isset($data['add_count'])) {
        throw new Exception("Missing required fields: recipe_id, add_count");
    }

    $recipe_id = (int)$data['recipe_id'];
    $add_count = (int)$data['add_count'];
    $user_id = isset($data['user_id']) ? (int)$data['user_id'] : null;
    $comment = isset($data['comment']) ? $data['comment'] : null;

    if ($add_count <= 0) {
        throw new Exception("Add count must be greater than 0");
    }

    $conn = new mysqli(DB_HOST, DB_USER, DB_PASS, DB_NAME);

    if ($conn->connect_error) {
        throw new Exception("Connection failed: " . $conn->connect_error);
    }

    // Start transaction
    $conn->begin_transaction();

    try {
        // 1. Check if recipe exists
        $check_stmt = $conn->prepare("SELECT id FROM recipes WHERE id = ?");
        $check_stmt->bind_param("i", $recipe_id);
        $check_stmt->execute();
        if ($check_stmt->get_result()->num_rows === 0) {
            throw new Exception("Recipe not found");
        }
        $check_stmt->close();

        // 2. Upsert into recipe_packets (Insert or Update)
        // We use INSERT ... ON DUPLICATE KEY UPDATE to handle both cases atomically
        $upsert_sql = "INSERT INTO recipe_packets (recipe_id, packets_count, updated_by, comment) 
                       VALUES (?, ?, ?, ?) 
                       ON DUPLICATE KEY UPDATE 
                       packets_count = packets_count + VALUES(packets_count), 
                       updated_by = VALUES(updated_by), 
                       comment = VALUES(comment)";
        
        $upsert_stmt = $conn->prepare($upsert_sql);
        $upsert_stmt->bind_param("iiis", $recipe_id, $add_count, $user_id, $comment);
        $upsert_stmt->execute();
        $upsert_stmt->close();

        // 3. Get the new total for history
        $get_total_stmt = $conn->prepare("SELECT packets_count FROM recipe_packets WHERE recipe_id = ?");
        $get_total_stmt->bind_param("i", $recipe_id);
        $get_total_stmt->execute();
        $result = $get_total_stmt->get_result();
        $row = $result->fetch_assoc();
        $new_total = $row['packets_count'];
        $get_total_stmt->close();

        // 4. Insert into history
        $history_sql = "INSERT INTO recipe_packet_history (recipe_id, change_amount, resulting_total, action, user_id, comment) 
                        VALUES (?, ?, ?, 'ADD', ?, ?)";
        $history_stmt = $conn->prepare($history_sql);
        $history_stmt->bind_param("iiiis", $recipe_id, $add_count, $new_total, $user_id, $comment);
        $history_stmt->execute();
        $history_stmt->close();

        // 5. Get global total for response
        $global_total_result = $conn->query("SELECT SUM(packets_count) as total FROM recipe_packets");
        $global_total_row = $global_total_result->fetch_assoc();
        $global_total = (int)$global_total_row['total'];

        // Commit transaction
        $conn->commit();

        $response["success"] = true;
        $response["message"] = "Added " . $add_count . " packets";
        $response["data"] = array(
            "recipe_id" => $recipe_id,
            "packets_available" => $new_total,
            "total_packets" => $global_total
        );

    } catch (Exception $e) {
        $conn->rollback();
        throw $e;
    }

    $conn->close();

} catch (Exception $e) {
    $response["message"] = $e->getMessage();
}

echo json_encode($response);
?>
