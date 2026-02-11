-- Add is_payment_approved column to track if user made payment at PG
ALTER TABLE `appointment_payment`
ADD COLUMN `appy_is_payment_approved` tinyint(1) DEFAULT 0 AFTER `appy_is_payment_received_post_cancel`;
