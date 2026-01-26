-- Remove apts_code column and change apts_meeting_id to VARCHAR in appointment table
ALTER TABLE appointment DROP COLUMN apts_code;
ALTER TABLE appointment MODIFY apts_meeting_id VARCHAR(32);

-- Change created_by and updated_by columns to VARCHAR in appointment_meetings table
ALTER TABLE appointment_meeting MODIFY created_by VARCHAR(50);
ALTER TABLE appointment_meeting MODIFY updated_by VARCHAR(50);

-- Change rescheduled_by column to VARCHAR in appointment_reschedule table
ALTER TABLE appointment_reschedule MODIFY rescheduled_by VARCHAR(50);

-- Truncated old invalid data
TRUNCATE `appointment_reschedule`;

-- Make all columns in appointment_reschedule table NOT NULL
ALTER TABLE `appointment_reschedule` 
CHANGE COLUMN `prev_slot_id` `prev_slot_id` BIGINT NOT NULL ,
CHANGE COLUMN `prev_starts_at` `prev_starts_at` DATETIME NOT NULL ,
CHANGE COLUMN `prev_ends_at` `prev_ends_at` DATETIME NOT NULL ,
CHANGE COLUMN `prev_doctor_id` `prev_doctor_id` BIGINT NOT NULL ,
CHANGE COLUMN `new_slot_id` `new_slot_id` BIGINT NOT NULL ,
CHANGE COLUMN `new_starts_at` `new_starts_at` DATETIME NOT NULL ,
CHANGE COLUMN `new_ends_at` `new_ends_at` DATETIME NOT NULL ,
CHANGE COLUMN `new_doctor_id` `new_doctor_id` BIGINT NOT NULL ,
CHANGE COLUMN `reschedule_reason` `reschedule_reason` TEXT NOT NULL ,
CHANGE COLUMN `rescheduled_by` `rescheduled_by` BIGINT NOT NULL ,
CHANGE COLUMN `rescheduled_by_user_type` `rescheduled_by_user_type` VARCHAR(20) NOT NULL ,
CHANGE COLUMN `rescheduled_at` `rescheduled_at` DATETIME NOT NULL ;

-- Truncated old invalid data
TRUNCATE `appointment`;

-- Update appointment table to make some fields not null
ALTER TABLE `appointment` 
CHANGE COLUMN `apts_date` `apts_date` DATE NOT NULL ,
CHANGE COLUMN `apts_starts_at` `apts_starts_at` DATETIME NOT NULL ,
CHANGE COLUMN `apts_ends_at` `apts_ends_at` DATETIME NOT NULL ,
CHANGE COLUMN `apts_status` `apts_status` ENUM('TENTATIVE', 'CONFIRMED', 'COMPLETED', 'CANCELLED') NOT NULL ,
CHANGE COLUMN `apts_total_amount` `apts_total_amount` DECIMAL(10,2) NOT NULL ,
CHANGE COLUMN `apts_is_free_appointment` `apts_is_free_appointment` TINYINT(1) NOT NULL ,
CHANGE COLUMN `apts_consultation_mode` `apts_consultation_mode` ENUM('ONLINE', 'OFFLINE') NOT NULL ,
CHANGE COLUMN `apts_clinical_category_id` `apts_clinical_category_id` BIGINT NOT NULL ,
CHANGE COLUMN `apts_appt_type_id` `apts_appt_type_id` BIGINT NOT NULL ,
CHANGE COLUMN `apts_reason` `apts_reason` TEXT NOT NULL ,
CHANGE COLUMN `apts_has_records_to_upload` `apts_has_records_to_upload` TINYINT(1) NOT NULL DEFAULT '0' ,
CHANGE COLUMN `apts_cancelled_by_id` `apts_cancelled_by_id` VARCHAR(50) NULL DEFAULT NULL ,
CHANGE COLUMN `created_at` `created_at` DATETIME NOT NULL ,
CHANGE COLUMN `updated_at` `updated_at` DATETIME NOT NULL ,
CHANGE COLUMN `updated_by_user_type` `updated_by_user_type` VARCHAR(20) NULL ,
CHANGE COLUMN `version` `version` BIGINT NOT NULL ;

-- Truncated old invalid data
TRUNCATE `appointment_meeting`;
TRUNCATE `appointment_meeting_participant`;
TRUNCATE `appointment_payment`;

-- Update appointment_payment table to make some fields not null
ALTER TABLE `appointment_payment` 
CHANGE COLUMN `appy_is_payment_received_post_cancel` `appy_is_payment_received_post_cancel` TINYINT(1) NOT NULL ,
CHANGE COLUMN `appy_is_payment_approved` `appy_is_payment_approved` TINYINT(1) NOT NULL DEFAULT '0' ,
CHANGE COLUMN `appy_needs_human_review` `appy_needs_human_review` TINYINT(1) NOT NULL DEFAULT '0' ;

-- Removed defaults to make them explicit
ALTER TABLE `appointment_payment` 
CHANGE COLUMN `appy_is_payment_received` `appy_is_payment_received` TINYINT(1) NOT NULL ,
CHANGE COLUMN `appy_is_payment_approved` `appy_is_payment_approved` TINYINT(1) NOT NULL ,
CHANGE COLUMN `appy_needs_human_review` `appy_needs_human_review` TINYINT(1) NOT NULL ;

-- Removed default value to make it explicit
ALTER TABLE `appointment` 
CHANGE COLUMN `apts_has_records_to_upload` `apts_has_records_to_upload` TINYINT(1) NOT NULL ;

-- Change apts_completed_by_id to VARCHAR in appointment table
ALTER TABLE `appointment` 
CHANGE COLUMN `apts_completed_by_id` `apts_completed_by_id` VARCHAR(50) NULL DEFAULT NULL ;





