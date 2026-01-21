-- Add lastPgSyncedAt column to track when payment was last synced with payment gateway
-- Placed after appy_pg_payment_id as requested
ALTER TABLE `appointment_payment`
ADD COLUMN `appy_last_pg_synced_at` DATETIME DEFAULT NULL AFTER `appy_pg_payment_id`;
