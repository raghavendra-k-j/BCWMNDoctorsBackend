ALTER TABLE `appointment`
DROP COLUMN `inactivated_reason`,
DROP COLUMN `inactivated_at`,
DROP COLUMN `activated_at`,
DROP COLUMN `is_active`,
DROP COLUMN `apts_meeting_expiry`,
DROP COLUMN `apts_access_token`,
DROP COLUMN `apts_meeting_link`,
DROP COLUMN `apts_payment_status`,
DROP COLUMN `apts_discount`,
ADD COLUMN `facility_id` BIGINT NULL DEFAULT NULL AFTER `appointment_id`,
CHANGE COLUMN `doctor_timeslots_id` `doctor_timeslots_id` BIGINT NULL DEFAULT NULL AFTER `doctor_id`,
CHANGE COLUMN `apts_code` `apts_code` VARCHAR(20) NULL DEFAULT NULL AFTER `doctor_timeslots_id`,
CHANGE COLUMN `apts_status` `apts_status` ENUM('TENTATIVE', 'CONFIRMED', 'COMPLETED', 'CANCELLED') NULL DEFAULT NULL AFTER `apts_ends_at`,
CHANGE COLUMN `apts_start` `apts_starts_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `apts_end` `apts_ends_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `apts_consultation_type` `apts_consultation_type` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `apts_fee_collected` `apts_fee_collected` DECIMAL(10,2) NULL DEFAULT NULL ,
CHANGE COLUMN `version` `version` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `is_free_appointment` `is_free_appointment` TINYINT(1) NULL DEFAULT NULL;



-- Drop and rename columns in a single ALTER TABLE statement
ALTER TABLE `appointment`
DROP COLUMN `apts_consultation_type`,
DROP COLUMN `apts_uid`,

-- Rename existing columns first (before referencing them in AFTER clauses)
CHANGE COLUMN `apts_fee_collected` `apts_total_amount` DECIMAL(10,2) NULL DEFAULT NULL,
CHANGE COLUMN `apts_payment_reference` `apts_payment_id` BIGINT NULL DEFAULT NULL,
CHANGE COLUMN `apts_reason_for_visit` `apts_reason` TEXT NULL DEFAULT NULL,
CHANGE COLUMN `apts_meeting_id` `apts_meeting_id` TINYTEXT NULL DEFAULT NULL,
CHANGE COLUMN `is_free_appointment` `is_free_appointment` TINYINT(1) NULL DEFAULT NULL,
CHANGE COLUMN `hold_expires_at` `hold_expires_at` DATETIME NULL DEFAULT NULL,

-- Now add new columns (referencing the renamed columns)
ADD COLUMN `apts_consultation_mode` ENUM('ONLINE', 'OFFLINE') NULL DEFAULT NULL AFTER `apts_total_amount`,
ADD COLUMN `apts_clinical_category_id` BIGINT NULL DEFAULT NULL AFTER `apts_consultation_mode`,
ADD COLUMN `apts_cancelled_at` DATETIME NULL AFTER `hold_expires_at`,
ADD COLUMN `apts_cancellation_reason` TEXT NULL AFTER `apts_cancelled_at`,
ADD COLUMN `apts_cancelled_by_patient_id` BIGINT NULL AFTER `apts_cancellation_reason`,
ADD COLUMN `apts_cancelled_by_staff_id` BIGINT NULL AFTER `apts_cancelled_by_patient_id`;




-- Recreate the appointment table from scratch
DROP TABLE IF EXISTS `appointment`;
CREATE TABLE `appointment` (
  `appointment_id` bigint NOT NULL AUTO_INCREMENT,
  `facility_id` bigint DEFAULT NULL,
  `branch_id` bigint DEFAULT NULL,
  `patient_id` bigint DEFAULT NULL,
  `doctor_id` bigint DEFAULT NULL,
  `doctor_timeslots_id` bigint DEFAULT NULL,
  `apts_code` varchar(20) DEFAULT NULL,
  `apts_date` date DEFAULT NULL,
  `apts_starts_at` datetime DEFAULT NULL,
  `apts_ends_at` datetime DEFAULT NULL,
  `apts_status` enum('TENTATIVE','CONFIRMED','COMPLETED','CANCELLED') DEFAULT NULL,
  `apts_meeting_id` bigint DEFAULT NULL,
  `apts_total_amount` decimal(10,2) DEFAULT NULL,
  `is_free_appointment` tinyint(1) DEFAULT NULL,
  `apts_payment_id` bigint DEFAULT NULL,
  `apts_consultation_mode` enum('ONLINE','OFFLINE') DEFAULT NULL,
  `apts_clinical_category_id` bigint DEFAULT NULL,
  `apts_type_id` bigint DEFAULT NULL,
  `apts_reason` text,
  `apts_symptoms` text DEFAULT NULL,
  `apts_notes` text,
  `hold_expires_at` datetime DEFAULT NULL,
  `apts_cancelled_at` datetime DEFAULT NULL,
  `apts_cancellation_reason` text,
  `apts_cancelled_by_patient_id` bigint DEFAULT NULL,
  `apts_cancelled_by_staff_id` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `version` bigint DEFAULT NULL,
  PRIMARY KEY (`appointment_id`),
  KEY `idx_appointment_branch` (`branch_id`),
  KEY `idx_appointment_patient` (`patient_id`),
  KEY `idx_appointment_doctor` (`doctor_id`),
  KEY `idx_appointment_timeslots` (`doctor_timeslots_id`)
);


-- Create the appointment_payment table
DROP TABLE IF EXISTS `appointment_payment`;
CREATE TABLE `appointment_payment` (
  `appointment_payments_id` bigint NOT NULL AUTO_INCREMENT,
  `appointment_id` bigint DEFAULT NULL,
  `appt_payment_uid` varchar(32) DEFAULT NULL,
  `appy_payment_status` varchar(50) DEFAULT NULL,
  `appy_payment_amount` decimal(10,2) DEFAULT NULL,
  `appy_payment_reference` varchar(255) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `created_by` bigint DEFAULT NULL,
  `updated_at` datetime NOT NULL,
  `version` int NOT NULL,
  PRIMARY KEY (`appointment_payments_id`),
  KEY `idx_appointment_payment_appt` (`appointment_id`)
);


-- Create the appointment_meeting table
DROP TABLE IF EXISTS `appointment_meeting`;
CREATE TABLE `appointment_meeting` (
  `appointment_meeting_id` bigint NOT NULL AUTO_INCREMENT,
  `appointment_id` bigint DEFAULT NULL,
  `doctor_link` varchar(255) DEFAULT NULL,
  `co_host_link` varchar(255) DEFAULT NULL,
  `patient_link` varchar(255) DEFAULT NULL,
  `co_participant_link` varchar(255) DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`appointment_meeting_id`),
  KEY `idx_appointment_meeting_appt` (`appointment_id`)
);


-- Create the appointment_reschedule table
DROP TABLE `appt_reschedule_history`
CREATE TABLE `appointment_reschedule` (
  `appointment_reschedule_id` bigint NOT NULL AUTO_INCREMENT,
  `appointment_id` bigint NOT NULL,
  `prev_slot_id` bigint DEFAULT NULL,
  `prev_starts_at` datetime DEFAULT NULL,
  `prev_ends_at` datetime DEFAULT NULL,
  `prev_doctor_id` bigint DEFAULT NULL,
  `new_slot_id` bigint DEFAULT NULL,
  `new_starts_at` datetime DEFAULT NULL,
  `new_ends_at` datetime DEFAULT NULL,
  `new_doctor_id` bigint DEFAULT NULL,
  `reschedule_reason` text DEFAULT NULL,
  `rescheduled_by` bigint DEFAULT NULL,
  `rescheduled_at` datetime DEFAULT NULL,
  PRIMARY KEY (`appointment_reschedule_id`),
  KEY `idx_appointment_reschedule_appt` (`appointment_id`)
);


-- DROP old appointment_meetings table
DROP TABLE `appointment_meetings`
DROP TABLE `appt_meeting`;



-- Create the appointment_refund table
DROP TABLE IF EXISTS `appointment_refund`;
CREATE TABLE `appointment_refund` (
  `appointment_refund_id` bigint NOT NULL AUTO_INCREMENT,
  `facility_id` bigint DEFAULT NULL,
  `appointment_id` bigint DEFAULT NULL,
  `appointment_payment_id` bigint DEFAULT NULL,
  `refund_uid` varchar(32) DEFAULT NULL,
  `refund_amount` decimal(10,2) NOT NULL,
  `refund_reason` varchar(500) DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  `initiated_by_staff_id` bigint DEFAULT NULL,
  `initiated_by_patient_id` bigint DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  `version` int NOT NULL,
  PRIMARY KEY (`appointment_refund_id`),
  KEY `idx_appointment_refund_facility` (`facility_id`),
  KEY `idx_appointment_refund_appt` (`appointment_id`),
  KEY `idx_appointment_refund_payment` (`appointment_payment_id`),
  KEY `idx_appointment_refund_status` (`status`)
);

ALTER TABLE `appointment`
CHANGE COLUMN `apts_type_id` `apts_appt_type_id` BIGINT NULL DEFAULT NULL ;
