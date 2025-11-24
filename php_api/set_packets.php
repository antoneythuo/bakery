<?php
header("Content-Type: application/json");
require_once 'config.php';

$response = array("success" => false, "message" => "", "data" => null);

try {
    $data = json_decode(file_get_contents("php://input"), true);
    if (empty($data)) $data = $_POST;

    if (!isset($data['recipe_id']) || !isset($data['new_count'])) {
        throw new Exception("Missing required fields: recipe_id, new_count");
    }

    $recipe_id = (int)$data['recipe_id'];
    $new_count = (int)$data['new_count'];
    $user_id = isset($data['user_id']) ? (int)$data['user_id'] : null;
    $comment = isset($data['comment']) ? $data['comment'] : null;

    if ($new_count < 0) {
        throw new Exception("Count cannot be negative");
    }

    $conn = new mysqli(DB_HOST, DB_USER, DB_PASS, DB_NAME);
    if ($conn->connect_error) throw new Exception("Connection failed: " . $conn->connect_error);

    $conn->begin_transaction();

    try {
        // Check recipe exists
        $check_stmt = $conn->prepare("SELECT id FROM recipes WHERE id = ?");
        $check_stmt->bind_param("i", $recipe_id);
        $check_stmt->execute();
        if ($check_stmt->get_result()->num_rows === 0) throw new Exception("Recipe not found");
        $check_stmt->close();

        // Calculate change amount for history
        $current_stmt = $conn->prepare("SELECT packets_count FROM recipe_packets WHERE recipe_id = ?");
        $current_stmt->bind_param("i", $recipe_id);
        $current_stmt->execute();
        $current_res = $current_stmt->get_result();
        $current_val = ($current_res->num_rows > 0) ? $current_res->fetch_assoc()['packets_count'] : 0;
        $current_stmt->close();
        
        $change_amount = $new_count - $current_val;

        // Upsert recipe_packets
        $upsert_sql = "INSERT INTO recipe_packets (recipe_id, packets_count, updated_by, comment) 
                       VALUES (?, ?, ?, ?) 
                       ON DUPLICATE KEY UPDATE 
                       packets_count = VALUES(packets_count), 
                       updated_by = VALUES(updated_by), 
                       comment = VALUES(comment)";
        $upsert_stmt = $conn->prepare($upsert_sql);
        $upsert_stmt->bind_param("iiis", $recipe_id, $new_count, $user_id, $comment);
        $upsert_stmt->execute();
        $upsert_stmt->close();

        // Insert history
        $history_sql = "INSERT INTO recipe_packet_history (recipe_id, change_amount, resulting_total, action, user_id, comment) 
                        VALUES (?, ?, ?, 'SET', ?, ?)";
        $history_stmt = $conn->prepare($history_sql);
        $history_stmt->bind_param("iiiis", $recipe_id, $change_amount, $new_count, $user_id, $comment);
        $history_stmt->execute();
        $history_stmt->close();

        // Global total
        $global_total_result = $conn->query("SELECT SUM(packets_count) as total FROM recipe_packets");
        $global_total = (int)$global_total_result->fetch_assoc()['total'];

        $conn->commit();

        $response["success"] = true;
        $response["message"] = "Packets set to " . $new_count;
        $response["data"] = array(
            "recipe_id" => $recipe_id,
            "packets_available" => $new_count,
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
