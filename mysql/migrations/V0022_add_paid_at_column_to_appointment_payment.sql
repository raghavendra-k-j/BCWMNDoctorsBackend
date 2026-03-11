-- Add paid_at column to appointment_payment table
-- This column stores the timestamp when the payment was actually made (from payment gateway)
-- It captures the Razorpay created_at timestamp converted to IST timezone
ALTER TABLE appointment_payment ADD COLUMN appy_paid_at TIMESTAMP NULL AFTER appy_last_pg_synced_at;

-- Modify column to DATETIME instead of TIMESTAMP
ALTER TABLE appointment_payment MODIFY COLUMN appy_paid_at DATETIME NULL;

-- Backfill existing successful payments with updated_at value
-- For payments where we don't have the exact payment time from gateway, use updated_at as fallback
SET SQL_SAFE_UPDATES = 0;
UPDATE appointment_payment
SET appy_paid_at = updated_at
WHERE appy_payment_status = 'SUCCESS' AND appy_paid_at IS NULL;
SET SQL_SAFE_UPDATES = 1;
