<?php
header("Content-Type: application/json");
require_once 'config.php';

$response = array("success" => false, "message" => "", "data" => null);

try {
    $data = json_decode(file_get_contents("php://input"), true);
    if (empty($data)) $data = $_POST;

    if (!isset($data['recipe_id']) || !isset($data['remove_count'])) {
        throw new Exception("Missing required fields: recipe_id, remove_count");
    }

    $recipe_id = (int)$data['recipe_id'];
    $remove_count = (int)$data['remove_count'];
    $user_id = isset($data['user_id']) ? (int)$data['user_id'] : null;
    $comment = isset($data['comment']) ? $data['comment'] : null;

    if ($remove_count <= 0) {
        throw new Exception("Remove count must be greater than 0");
    }

    $conn = new mysqli(DB_HOST, DB_USER, DB_PASS, DB_NAME);
    if ($conn->connect_error) throw new Exception("Connection failed: " . $conn->connect_error);

    $conn->begin_transaction();

    try {
        // Check current count
        $check_stmt = $conn->prepare("SELECT packets_count FROM recipe_packets WHERE recipe_id = ?");
        $check_stmt->bind_param("i", $recipe_id);
        $check_stmt->execute();
        $res = $check_stmt->get_result();
        
        if ($res->num_rows === 0) {
            throw new Exception("No packets found for this recipe");
        }
        
        $current_count = $res->fetch_assoc()['packets_count'];
        $check_stmt->close();

        if ($current_count < $remove_count) {
            throw new Exception("Insufficient packets. Available: " . $current_count);
        }

        $new_count = $current_count - $remove_count;

        // Update count
        $update_stmt = $conn->prepare("UPDATE recipe_packets SET packets_count = ?, updated_by = ?, comment = ? WHERE recipe_id = ?");
        $update_stmt->bind_param("iisi", $new_count, $user_id, $comment, $recipe_id);
        $update_stmt->execute();
        $update_stmt->close();

        // Insert history
        $history_sql = "INSERT INTO recipe_packet_history (recipe_id, change_amount, resulting_total, action, user_id, comment) 
                        VALUES (?, ?, ?, 'REMOVE', ?, ?)";
        $history_stmt = $conn->prepare($history_sql);
        $change_amount = -$remove_count; // Negative for removal
        $history_stmt->bind_param("iiiis", $recipe_id, $change_amount, $new_count, $user_id, $comment);
        $history_stmt->execute();
        $history_stmt->close();

        // Global total
        $global_total_result = $conn->query("SELECT SUM(packets_count) as total FROM recipe_packets");
        $global_total = (int)$global_total_result->fetch_assoc()['total'];

        $conn->commit();

        $response["success"] = true;
        $response["message"] = "Removed " . $remove_count . " packets";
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
