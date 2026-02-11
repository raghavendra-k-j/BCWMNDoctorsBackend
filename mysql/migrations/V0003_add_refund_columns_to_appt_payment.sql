SET SQL_SAFE_UPDATES = 0;

-- Add refundedAmount column to appointment_payment table after net_amount
-- This column stores the amount refunded to the patient after cancellation
-- to avoid complex joins with the cancellation table for list queries
ALTER TABLE appointment_payment ADD COLUMN appy_refunded_amount DECIMAL(10, 2) NULL AFTER appy_net_amount;

-- Migrate existing refund amounts from the cancellation table
-- This ensures we don't lose any historical refund data
UPDATE appointment_payment pay
INNER JOIN appointment_cancellation c ON pay.appointment_id = c.appointment_id
SET pay.appy_refunded_amount = c.apcl_refund_amount
WHERE c.apcl_refund_amount IS NOT NULL AND c.apcl_refund_amount > 0;

SET SQL_SAFE_UPDATES = 1;

