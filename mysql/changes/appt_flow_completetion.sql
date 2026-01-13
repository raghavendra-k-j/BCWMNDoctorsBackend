-- Adding audit columns to messaging_template table to track creation and updates
ALTER TABLE messaging_template
ADD COLUMN created_at DATETIME(6) DEFAULT NULL,
ADD COLUMN created_by BIGINT DEFAULT NULL,
ADD COLUMN updated_at DATETIME(6) DEFAULT NULL,
ADD COLUMN updated_by BIGINT DEFAULT NULL;


-- Added meeting participants table required for auditing and loggin of meeting participants
-- and to restrict number of participants in a meeting
CREATE TABLE `meeting_participant` (
  `meeting_participant_id` VARCHAR(32) NOT NULL,
  `meeting_id` BIGINT NOT NULL,
  `staff_id` BIGINT DEFAULT NULL,
  `patient_id` BIGINT DEFAULT NULL,
  `session_token` VARCHAR(255) DEFAULT NULL,
  `joined_at` DATETIME DEFAULT NULL,
  `left_at` DATETIME DEFAULT NULL,
  `last_active_at` DATETIME DEFAULT NULL,
  `created_at` DATETIME DEFAULT NULL,
  `updated_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`meeting_participant_id`),
  KEY `idx_meeting_participant_meeting` (`meeting_id`),
  KEY `idx_meeting_participant_staff` (`staff_id`),
  KEY `idx_meeting_participant_patient` (`patient_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;



-- Add meeting_uid column (36 is standard for UUIDs)
ALTER TABLE `appointment_meeting`
ADD COLUMN `meeting_uid` VARCHAR(36) DEFAULT NULL AFTER `appointment_id`;

-- Add started_at column
ALTER TABLE `appointment_meeting`
ADD COLUMN `started_at` DATETIME DEFAULT NULL AFTER `meeting_uid`;

-- Add ended_at column
ALTER TABLE `appointment_meeting`
ADD COLUMN `ended_at` DATETIME DEFAULT NULL AFTER `started_at`;

-- Add index for meeting_uid
ALTER TABLE `appointment_meeting`
ADD INDEX `idx_appointment_meeting_uid` (`meeting_uid`);

-- Drop deprecated link columns
ALTER TABLE `appointment_meeting`
DROP COLUMN `doctor_link`,
DROP COLUMN `co_host_link`,
DROP COLUMN `patient_link`,
DROP COLUMN `co_participant_link`;


-- Update uid columns to use UUIDs
UPDATE `appointment_meeting`
SET `meeting_uid` = UUID()
WHERE `meeting_uid` IS NULL;



-- =====================================================
-- Migration: V2026_01_10_01__add_pg_payment_and_refund_ref_ids.sql
-- Purpose: Add payment ID to appointment_payment table and refund reference ID to appointment_refund table
--          Required for production refund processing via Razorpay
-- Date: 2026-01-10
-- =====================================================

-- Add pg_payment_id column to appointment_payment table
-- This stores the Razorpay payment ID (e.g., pay_...) which is required for initiating refunds
ALTER TABLE appointment_payment
    ADD COLUMN pg_payment_id VARCHAR(64) NULL AFTER appy_payment_reference;

-- Add pg_refund_ref_id column to appointment_refund table
-- This stores the Razorpay refund ID (e.g., rfnd_...) returned after refund is created
ALTER TABLE appointment_refund
    ADD COLUMN pg_refund_ref_id VARCHAR(64) NULL AFTER status;

-- Add index for faster lookup by pg_payment_id (optional but recommended)
CREATE INDEX idx_appt_payment_pg_payment_id ON appointment_payment(pg_payment_id);

-- Add index for faster lookup by pg_refund_ref_id (optional but recommended)
CREATE INDEX idx_appt_refund_pg_refund_ref_id ON appointment_refund(pg_refund_ref_id);



