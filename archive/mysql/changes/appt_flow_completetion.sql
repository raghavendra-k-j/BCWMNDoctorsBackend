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



------------------------------ NOT RUN YET ---------------
------ADD FEE to capture the payment gateway fee ------------------------------------------------------------------------------------------------------------
ALTER TABLE appointment_payment ADD COLUMN pg_fee DECIMAL(19,4);

-- ============================================================================
-- Meeting Participant Schema Migration
-- Date: 2026-01-13
-- Description: 
--   1. Changes meeting_participant_id from VARCHAR(32) to BIGINT with AUTO_INCREMENT
--   2. Adds password column for participant authentication
--   3. Adds is_live column to track active meeting sessions
-- Note: No existing data to migrate - clean schema change
-- ============================================================================

-- ============================================================================
-- STEP 1: Drop existing primary key and old column
-- ============================================================================

-- Drop the existing primary key constraint
ALTER TABLE meeting_participant 
    DROP PRIMARY KEY;

-- Drop the old VARCHAR meeting_participant_id column
ALTER TABLE meeting_participant 
    DROP COLUMN meeting_participant_id;

-- ============================================================================
-- STEP 2: Add new BIGINT AUTO_INCREMENT primary key
-- ============================================================================

-- Add new BIGINT AUTO_INCREMENT primary key
ALTER TABLE meeting_participant 
    ADD COLUMN meeting_participant_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY FIRST;

-- ============================================================================
-- STEP 3: Add password column
-- ============================================================================

-- Add password column after meeting_id for participant authentication
ALTER TABLE meeting_participant 
    ADD COLUMN password VARCHAR(16) NULL AFTER meeting_id;

-- ============================================================================
-- STEP 4: Add is_live column
-- ============================================================================

-- Add is_live column to track active meeting sessions
ALTER TABLE meeting_participant 
    ADD COLUMN is_live BOOLEAN DEFAULT FALSE AFTER last_active_at;

-- ============================================================================
-- STEP 5: Create indexes for performance
-- ============================================================================

-- Index for id + password lookup (used in authentication)
CREATE INDEX idx_meeting_participant_id_password ON meeting_participant(meeting_participant_id, password);

-- Indexes for active meeting lookup by staff or patient
CREATE INDEX idx_meeting_participant_staff_live ON meeting_participant(staff_id, is_live);
CREATE INDEX idx_meeting_participant_patient_live ON meeting_participant(patient_id, is_live);

-- ============================================================================
-- STEP 6: Generate passwords for existing participants
-- ============================================================================

-- Generate 8-character alphanumeric passwords for any existing participants with NULL password

SET SQL_SAFE_UPDATES = 0;

UPDATE meeting_participant 
SET password = LOWER(SUBSTRING(MD5(CONCAT(RAND(), meeting_participant_id, NOW())), 1, 8))
WHERE password IS NULL;

SET SQL_SAFE_UPDATES = 1;

-- ============================================================================
-- VERIFICATION: Check schema
-- ============================================================================

-- Uncomment to verify:
-- DESCRIBE meeting_participant;
-- SELECT meeting_participant_id, password, is_live FROM meeting_participant;



-- ============================================================================
-- ApptEntity Audit Fields Migration - Schema Changes Only
-- Date: 2026-01-13
-- ============================================================================

-- PART 1: Add new columns in proper positions

-- Add Cancelled By
ALTER TABLE appointment ADD COLUMN cancelled_by_id BIGINT NULL AFTER apts_cancellation_reason;

-- Add Cancelled By User Type and Cancellation Reason Code
ALTER TABLE appointment ADD COLUMN apts_cancelled_by_user_type VARCHAR(20) NULL AFTER cancelled_by_id;
ALTER TABLE appointment ADD COLUMN apts_cancellation_reason_code VARCHAR(30) NULL AFTER apts_cancelled_by_user_type;

-- Add Audit User Type Columns
ALTER TABLE appointment ADD COLUMN created_by_user_type VARCHAR(20) NULL AFTER created_by;
ALTER TABLE appointment ADD COLUMN updated_by_user_type VARCHAR(20) NULL AFTER updated_by;

-- Add Has Records To Upload Flag
ALTER TABLE appointment ADD COLUMN apts_has_records_to_upload BOOLEAN DEFAULT FALSE AFTER apts_notes;

-- PART 2: Drop old columns (data will be lost)
ALTER TABLE appointment DROP COLUMN apts_cancelled_by_patient_id;
ALTER TABLE appointment DROP COLUMN apts_cancelled_by_staff_id;

-- ============================================================================
-- Doctor Slot Audit Fields Migration
-- Purpose: Add created_by_user_type and updated_by_user_type to doctor_slot table
-- to track user type for audit logs, similar to appointment table.
-- Date: 2026-01-13
-- ============================================================================

ALTER TABLE `doctor_timeslots` ADD COLUMN created_by_user_type VARCHAR(20) NULL AFTER created_by;
ALTER TABLE `doctor_timeslots` ADD COLUMN updated_by_user_type VARCHAR(20) NULL AFTER updated_by;


-- ============================================================================
-- Audit Table - Allow NULL for user_name (System Actions Support)
-- Purpose: Allow null user_name for system-initiated actions (scheduled jobs, timeouts)
-- Date: 2026-01-13
-- ============================================================================

ALTER TABLE `audit_log` MODIFY COLUMN `audt_user_name` VARCHAR(120) NULL;
ALTER TABLE `audit_log` MODIFY COLUMN `audt_user_type` VARCHAR(20) NULL;
ALTER TABLE `audit_log` 
CHANGE COLUMN `audt_user_type` `audt_user_type` VARCHAR(20) NULL DEFAULT NULL AFTER `audt_new_value`;



-- ============================================================================
-- Doctor Slot - Ensure NULL allowed for updated_by fields (System Actions)
-- Purpose: Allow system-initiated slot releases without user context
-- Date: 2026-01-13
-- ============================================================================

ALTER TABLE doctor_slot MODIFY COLUMN updated_by BIGINT NULL;
ALTER TABLE doctor_slot MODIFY COLUMN updated_by_user_type VARCHAR(20) NULL;


-- ============================================================================
-- Appointment Payment - Change Column Names
-- Purpose: Rename columns for better clarity and consistency
-- Date: 2026-01-13
-- ============================================================================
ALTER TABLE `appointment_payment` 
CHANGE COLUMN `pg_fee` `pg_fee` DECIMAL(10,2) NULL DEFAULT NULL AFTER `pg_payment_id`,
CHANGE COLUMN `appy_payment_reference` `pg_order_id` VARCHAR(255) NULL DEFAULT NULL ,
CHANGE COLUMN `pg_payment_id` `pg_payment_id` VARCHAR(255) NULL DEFAULT NULL ;


-- ============================================================================
-- Appointment Payment Audit Fields Migration
-- Purpose: Add complete audit tracking support with user type tracking
-- Date: 2026-01-13
-- ============================================================================

ALTER TABLE appointment_payment ADD COLUMN updated_by BIGINT NULL AFTER updated_at;
ALTER TABLE appointment_payment ADD COLUMN created_by_user_type VARCHAR(20) NULL AFTER created_by;
ALTER TABLE appointment_payment ADD COLUMN updated_by_user_type VARCHAR(20) NULL AFTER updated_by;


-- ============================================================================
-- Appointment Payment - Change Column Names
-- Purpose: Rename columns for better clarity and consistency
-- Date: 2026-01-13
-- ============================================================================
ALTER TABLE `appointment_payment` 
CHANGE COLUMN `pg_order_id` `appy_pg_order_id` VARCHAR(64) NULL DEFAULT NULL ,
CHANGE COLUMN `pg_payment_id` `appy_pg_payment_id` VARCHAR(64) NULL DEFAULT NULL ,
CHANGE COLUMN `pg_fee` `appy_pg_fee` DECIMAL(10,2) NULL DEFAULT NULL ;


-- ============================================================================
-- Appointment - Change Column Names
-- Purpose: Rename columns for better clarity and consistency
-- Date: 2026-01-13
-- ============================================================================
ALTER TABLE `appointment` 
CHANGE COLUMN `is_free_appointment` `apts_is_free_appointment` TINYINT(1) NULL DEFAULT NULL ,
CHANGE COLUMN `hold_expires_at` `apts_hold_expires_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `cancelled_by_id` `apts_cancelled_by_id` BIGINT NULL DEFAULT NULL ;



-- ============================================================================
-- Doctor Timeslots - Change Column Names
-- Purpose: Rename columns for better clarity and consistency
-- Date: 2026-01-13
-- ============================================================================
ALTER TABLE `doctor_timeslots` 
CHANGE COLUMN `hold_expires_at` `dtsl_hold_expires_at` DATETIME NULL DEFAULT NULL AFTER `dtsl_status`;


ALTER TABLE `appointment_meeting` 
CHANGE COLUMN `started_at` `aptm_started_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `ended_at` `aptm_ended_at` DATETIME NULL DEFAULT NULL ;


-- ============================================================================
-- Appointment Meeting Audit Fields Migration
-- Purpose: Add complete audit tracking support with user type tracking
-- Date: 2026-01-13
-- ============================================================================

ALTER TABLE `appointment_meeting` ADD COLUMN `created_by` BIGINT NULL AFTER `created_at`;
ALTER TABLE `appointment_meeting` ADD COLUMN `created_by_user_type` VARCHAR(20) NULL AFTER `created_by`;
ALTER TABLE `appointment_meeting` ADD COLUMN `updated_by` BIGINT NULL AFTER `updated_at`;
ALTER TABLE `appointment_meeting` ADD COLUMN `updated_by_user_type` VARCHAR(20) NULL AFTER `updated_by`;


-- ============================================================================
-- Appointment Meeting Participant Table Migration
-- Purpose: Rename table and columns to match new Consts
-- Date: 2026-01-13
-- ============================================================================

-- 1. Rename the table
RENAME TABLE `meeting_participant` TO `appointment_meeting_participant`;

-- 2. Rename existing columns to match new Consts
ALTER TABLE `appointment_meeting_participant`
CHANGE COLUMN `meeting_id` `appointment_meeting_id` BIGINT NOT NULL,
CHANGE COLUMN `password` `ampt_password` VARCHAR(16) DEFAULT NULL,
CHANGE COLUMN `session_token` `ampt_session_token` VARCHAR(255) DEFAULT NULL,
CHANGE COLUMN `joined_at` `ampt_joined_at` DATETIME DEFAULT NULL,
CHANGE COLUMN `left_at` `ampt_left_at` DATETIME DEFAULT NULL,
CHANGE COLUMN `last_active_at` `ampt_last_active_at` DATETIME DEFAULT NULL,
CHANGE COLUMN `is_live` `ampt_is_live` TINYINT(1) DEFAULT '0';

ALTER TABLE `appointment_meeting_participant`
ADD COLUMN `user_type` VARCHAR(20) DEFAULT NULL AFTER `appointment_meeting_id`, -- Assuming Enum is String
ADD COLUMN `user_id` BIGINT DEFAULT NULL AFTER `user_type`;

-- Migrate Staff
UPDATE `appointment_meeting_participant`
SET `user_type` = 'STAFF', `user_id` = `staff_id`
WHERE `staff_id` IS NOT NULL;

-- Migrate Patients
UPDATE `appointment_meeting_participant`
SET `user_type` = 'PATIENT', `user_id` = `patient_id`
WHERE `patient_id` IS NOT NULL;



-- ============================================================================
-- Appointment Reschedule - Add User Type Tracking
-- Purpose: Add user type tracking to reschedule history for audit compliance
-- Date: 2026-01-14
-- ============================================================================

-- Add user type tracking to reschedule history
ALTER TABLE appointment_reschedule
    ADD COLUMN rescheduled_by_user_type VARCHAR(20) NULL
    AFTER rescheduled_by;



-- ============================================================================
-- Appointment Refund - Add User Type Tracking
-- Purpose: Consolidate refund audit tracking with user type support
-- Date: 2026-01-14
-- ============================================================================

-- Add new consolidated audit fields
ALTER TABLE appointment_refund
    ADD COLUMN created_by BIGINT NULL AFTER appointment_payment_id,
    ADD COLUMN created_by_user_type VARCHAR(20) NULL AFTER created_by,
    ADD COLUMN updated_by BIGINT NULL AFTER updated_at,
    ADD COLUMN updated_by_user_type VARCHAR(20) NULL AFTER updated_by;

-- Migrate existing data from initiated_by fields (if they exist)
-- TURN OFF SAFETY
SET SQL_SAFE_UPDATES = 0;
UPDATE appointment_refund
SET created_by = initiated_by_staff_id,
    created_by_user_type = 'STAFF'
WHERE initiated_by_staff_id IS NOT NULL;

UPDATE appointment_refund
SET created_by = initiated_by_patient_id,
    created_by_user_type = 'PATIENT'
WHERE initiated_by_patient_id IS NOT NULL;

-- TURN ON SAFETY
SET SQL_SAFE_UPDATES = 1;

-- Drop old columns if they exist
ALTER TABLE appointment_refund
    DROP COLUMN initiated_by_staff_id,
    DROP COLUMN initiated_by_patient_id;


-- ============================================
-- Refund Enhancement: Two-tier system with PG fee tracking
-- ============================================

-- Add payment breakdown columns
ALTER TABLE appointment_refund
    ADD COLUMN amount_paid DECIMAL(10,2) NULL AFTER refund_uid,
    ADD COLUMN pg_fee_deducted DECIMAL(10,2) NULL DEFAULT 0 AFTER amount_paid,
    ADD COLUMN amount_after_pg_fee DECIMAL(10,2) NULL AFTER pg_fee_deducted;

-- Add refund tier columns
ALTER TABLE appointment_refund
    ADD COLUMN refund_tier VARCHAR(10) NULL AFTER amount_after_pg_fee,
    ADD COLUMN refund_percentage INT NULL AFTER refund_tier;

-- Add calculated amount (keep existing refund_amount, add calculated)
ALTER TABLE appointment_refund
    ADD COLUMN calculated_refund_amount DECIMAL(10,2) NULL AFTER refund_percentage;

-- Rename refund_amount to final_refund_amount
ALTER TABLE appointment_refund
    CHANGE COLUMN refund_amount final_refund_amount DECIMAL(10,2) NULL;

-- Add staff edit tracking columns
ALTER TABLE appointment_refund
    ADD COLUMN is_amount_edited BOOLEAN NULL DEFAULT FALSE AFTER final_refund_amount,
    ADD COLUMN amount_edited_reason VARCHAR(500) NULL AFTER is_amount_edited;


ALTER TABLE appointment_refund
    DROP COLUMN `is_amount_edited`;


-- Rearranged and removed redundant columns
ALTER TABLE `appointment_refund`
DROP COLUMN `refund_reason`,
DROP COLUMN `refund_uid`,
CHANGE COLUMN `pg_refund_ref_id` `pg_refund_id` VARCHAR(64) NULL DEFAULT NULL AFTER `appointment_payment_id`,
CHANGE COLUMN `status` `status` VARCHAR(20) NULL DEFAULT NULL AFTER `pg_refund_id`,
CHANGE COLUMN `created_by` `created_by` BIGINT NULL DEFAULT NULL AFTER `created_at`,
CHANGE COLUMN `created_by_user_type` `created_by_user_type` VARCHAR(20) NULL DEFAULT NULL AFTER `created_by`;

-- Remove redundant payment breakdown columns
ALTER TABLE `appointment_refund`
  DROP COLUMN `amount_paid`,
  DROP COLUMN `pg_fee_deducted`,
  DROP COLUMN `amount_after_pg_fee`;

ALTER TABLE `appointment_meeting`
CHANGE COLUMN `started_at` `aptm_started_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `ended_at` `aptm_ended_at` DATETIME NULL DEFAULT NULL ;


