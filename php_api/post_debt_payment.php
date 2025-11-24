<?php
require_once 'config.php';
header('Content-Type: application/json');

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    echo json_encode(['success' => false, 'message' => 'Database connection failed']);
    exit;
}

// Get JSON input
$input = json_decode(file_get_contents('php://input'), true);

$customer_id = isset($input['customer_id']) ? intval($input['customer_id']) : 0;
$paid_amount = isset($input['paid_amount']) ? floatval($input['paid_amount']) : 0;
$payment_date = isset($input['payment_date']) ? $input['payment_date'] : date('Y-m-d');
$notes = isset($input['notes']) ? $input['notes'] : '';

// Validate
if ($customer_id <= 0 || $paid_amount <= 0) {
    echo json_encode(['success' => false, 'message' => 'Invalid customer_id or paid_amount']);
    exit;
}

$conn->begin_transaction();

try {
    // 1. Insert debt_payment record
    $stmt = $conn->prepare("INSERT INTO debt_payments (customer_id, paid_amount, payment_date, notes) VALUES (?, ?, ?, ?)");
    $stmt->bind_param('idss', $customer_id, $paid_amount, $payment_date, $notes);
    $stmt->execute();
    $payment_id = $conn->insert_id;
    $stmt->close();

    $remaining = $paid_amount;

    // 2. Get all unpaid sale_items for customer (FIFO - oldest first)
    $stmt = $conn->prepare("
        SELECT si.id, si.sale_id, si.line_total, si.amount_paid
        FROM sale_items si
        JOIN sales s ON s.id = si.sale_id
        WHERE s.customer_id = ?
          AND (si.line_total - si.amount_paid) > 0
        ORDER BY si.created_at ASC
        FOR UPDATE
    ");
    $stmt->bind_param('i', $customer_id);
    $stmt->execute();
    $result = $stmt->get_result();
    $rows = $result->fetch_all(MYSQLI_ASSOC);
    $stmt->close();

    $allocations = [];

    // 3. Allocate payment FIFO
    foreach ($rows as $row) {
        if ($remaining <= 0) break;

        $due = floatval($row['line_total']) - floatval($row['amount_paid']);
        $allocate = min($due, $remaining);

        // Insert allocation record
        $stmt = $conn->prepare("INSERT INTO sale_item_payments (payment_id, sale_item_id, allocated_amount) VALUES (?, ?, ?)");
        $stmt->bind_param('iid', $payment_id, $row['id'], $allocate);
        $stmt->execute();
        $stmt->close();

        // Update sale_items.amount_paid
        $stmt = $conn->prepare("UPDATE sale_items SET amount_paid = amount_paid + ? WHERE id = ?");
        $stmt->bind_param('di', $allocate, $row['id']);
        $stmt->execute();
        $stmt->close();

        $allocations[] = [
            'sale_item_id' => intval($row['id']),
            'sale_id' => intval($row['sale_id']),
            'allocated' => $allocate
        ];

        $remaining -= $allocate;

        // Check if this sale_item is now fully paid
        $stmt = $conn->prepare("SELECT amount_paid, line_total FROM sale_items WHERE id = ?");
        $stmt->bind_param('i', $row['id']);
        $stmt->execute();
        $si_result = $stmt->get_result();
        $si = $si_result->fetch_assoc();
        $stmt->close();

        if (floatval($si['amount_paid']) >= floatval($si['line_total'])) {
            // Check if entire sale is now fully paid
            $stmt = $conn->prepare("
                SELECT COUNT(*) as unpaid_count
                FROM sale_items
                WHERE sale_id = ? AND (line_total - amount_paid) > 0
            ");
            $stmt->bind_param('i', $row['sale_id']);
            $stmt->execute();
            $sale_result = $stmt->get_result();
            $sale_row = $sale_result->fetch_assoc();
            $unpaid_count = intval($sale_row['unpaid_count']);
            $stmt->close();

            if ($unpaid_count == 0) {
                // Mark sale as PAID
                $stmt = $conn->prepare("UPDATE sales SET status = 'PAID' WHERE id = ?");
                $stmt->bind_param('i', $row['sale_id']);
                $stmt->execute();
                $stmt->close();
            }
        }
    }

    // 4. Handle overpayment (remaining credit)
    $remaining_credit = 0.00;
    if ($remaining > 0) {
        // Check if customer_credits record exists
        $stmt = $conn->prepare("SELECT id, amount FROM customer_credits WHERE customer_id = ?");
        $stmt->bind_param('i', $customer_id);
        $stmt->execute();
        $result = $stmt->get_result();
        
        if ($result->num_rows > 0) {
            // Update existing credit
            $credit_row = $result->fetch_assoc();
            $new_amount = floatval($credit_row['amount']) + $remaining;
            $stmt->close();
            
            $stmt = $conn->prepare("UPDATE customer_credits SET amount = ? WHERE customer_id = ?");
            $stmt->bind_param('di', $new_amount, $customer_id);
            $stmt->execute();
            $stmt->close();
            $remaining_credit = $new_amount;
        } else {
            // Insert new credit
            $stmt->close();
            $stmt = $conn->prepare("INSERT INTO customer_credits (customer_id, amount) VALUES (?, ?)");
            $stmt->bind_param('id', $customer_id, $remaining);
            $stmt->execute();
            $stmt->close();
            $remaining_credit = $remaining;
        }
    }

    // 5. Get updated customer total due
    $stmt = $conn->prepare("
        SELECT SUM(si.line_total - si.amount_paid) as total_due
        FROM sale_items si
        JOIN sales s ON s.id = si.sale_id
        WHERE s.customer_id = ?
          AND (si.line_total - si.amount_paid) > 0
    ");
    $stmt->bind_param('i', $customer_id);
    $stmt->execute();
    $result = $stmt->get_result();
    $total_row = $result->fetch_assoc();
    $customer_total_due = floatval($total_row['total_due']);
    $stmt->close();



    // Record Payment in payments table
    $customer_name = "Unknown Customer";
    if ($customer_id) {
        $stmt = $conn->prepare("SELECT customer_name FROM customer WHERE customer_id = ?");
        $stmt->bind_param("i", $customer_id);
        $stmt->execute();
        $res = $stmt->get_result();
        if ($row = $res->fetch_assoc()) {
            $customer_name = $row['customer_name'];
        }
        $stmt->close();
    }

    $payment_time = date('H:i:s');
    $payment_type = 'DEBT';

    $stmt = $conn->prepare("INSERT INTO payments (customer_name, amount, payment_date, payment_time, type) VALUES (?, ?, ?, ?, ?)");
    $stmt->bind_param("sdsss", $customer_name, $paid_amount, $payment_date, $payment_time, $payment_type);
    $stmt->execute();
    $stmt->close();

    $conn->commit();

    echo json_encode([
        'success' => true,
        'message' => 'Payment applied successfully',
        'data' => [
            'payment_id' => $payment_id,
            'paid_amount' => $paid_amount,
            'allocations' => $allocations,
            'remaining_credit' => $remaining_credit,
            'customer_total_due' => $customer_total_due
        ]
    ]);

} catch (Exception $e) {
    $conn->rollback();
    echo json_encode(['success' => false, 'message' => 'Error processing payment: ' . $e->getMessage()]);
}

$conn->close();
?>
