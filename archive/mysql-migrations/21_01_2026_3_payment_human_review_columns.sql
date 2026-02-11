-- Add human review tracking columns
ALTER TABLE `appointment_payment`
ADD COLUMN `appy_needs_human_review` tinyint(1) DEFAULT 0 AFTER `appy_pg_payment_id`,
ADD COLUMN `appy_human_review_reason` VARCHAR(50) DEFAULT NULL AFTER `appy_needs_human_review`;
