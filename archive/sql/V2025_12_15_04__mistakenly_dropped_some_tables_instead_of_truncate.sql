SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE `wmn_dev`.`appointment`,
           `wmn_dev`.`appointment_meetings`,
           `wmn_dev`.`appointment_notifications`,
           `wmn_dev`.`appointment_payment`,
           `wmn_dev`.`appt_reschedule_history`,
           `wmn_dev`.`appt_refund`;

SET FOREIGN_KEY_CHECKS = 1;



-- ============================================================
-- STEP 1: CREATE TABLES (Clean, No Foreign Keys yet)
-- ============================================================

-- 1.1 Table: doctor_timeslots
-- Updated to BIGINT IDs and included context columns (appointment_id, hold_expires_at)
CREATE TABLE `doctor_timeslots` (
  `doctor_timeslots_id` bigint NOT NULL AUTO_INCREMENT,
  `facility_id` bigint DEFAULT NULL,
  `branch_id` bigint DEFAULT NULL,
  `doctor_availability_id` bigint DEFAULT NULL,
  `doctor_id` bigint DEFAULT NULL,

  -- Slot Details
  `dtsl_slot_date` date DEFAULT NULL,
  `dtsl_slot_starts_at` datetime DEFAULT NULL,
  `dtsl_slot_ends_at` datetime DEFAULT NULL,
  `dtsl_is_booked` tinyint DEFAULT NULL,
  `dtsl_booked_by` text,
  `dtsl_booking_date` date DEFAULT NULL,
  `dtsl_status` enum('Booked','Available','On Hold','Unavailable','Cancelled') DEFAULT NULL,

  -- New Context Columns (Slot Release Feature)
  `appointment_id` bigint DEFAULT NULL,
  `hold_expires_at` datetime DEFAULT NULL,

  -- Lifecycle & Audit
  `is_active` tinyint(1) DEFAULT NULL,
  `inactivated_at` datetime DEFAULT NULL,
  `inactivated_reason` varchar(150) DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  `version` bigint DEFAULT 0,

  PRIMARY KEY (`doctor_timeslots_id`),
  KEY `idx_dtsl_branch` (`branch_id`),
  KEY `idx_dtsl_doctor` (`doctor_id`),
  KEY `idx_dtsl_date` (`dtsl_slot_date`),
  KEY `idx_dtsl_appt` (`appointment_id`)
) ENGINE=InnoDB AUTO_INCREMENT=301 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 1.2 Table: appointment
-- IDs upgraded to BIGINT to match doctor_timeslots
CREATE TABLE `appointment` (
  `appointment_id` bigint NOT NULL AUTO_INCREMENT,
  `branch_id` bigint DEFAULT NULL,
  `apts_code` text,
  `patient_id` bigint DEFAULT NULL,
  `doctor_id` bigint DEFAULT NULL,
  `apts_uid` varchar(32) DEFAULT NULL,
  `doctor_timeslots_id` bigint DEFAULT NULL,
  `apts_date` date DEFAULT NULL,
  `apts_start` time DEFAULT NULL,
  `apts_end` time DEFAULT NULL,
  `apts_consultation_type` int DEFAULT NULL,
  `apts_status` enum('DRAFT','TENTATIVE','CONFIRMED','COMPLETED','CANCELLED','PENDINGCONFIRMATION') DEFAULT NULL,
  `apts_reason_for_visit` text,
  `apts_fee_collected` mediumtext,
  `apts_discount` int DEFAULT NULL,
  `apts_payment_status` text,
  `apts_payment_reference` text,
  `apts_meeting_link` text,
  `apts_meeting_id` tinytext,
  `apts_access_token` text,
  `apts_meeting_expiry` datetime DEFAULT NULL,
  `apts_symptoms` varchar(50) DEFAULT NULL,
  `apts_total_amount` decimal(10,2) DEFAULT NULL,
  `apts_notes` text,

  -- Lifecycle
  `is_active` tinyint(1) DEFAULT NULL,
  `activated_at` timestamp NULL DEFAULT NULL,
  `inactivated_at` timestamp NULL DEFAULT NULL,
  `inactivated_reason` varchar(200) DEFAULT NULL,

  -- Audit
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,

  -- Consolidated Features
  `version` int DEFAULT 0,
  `is_free_appointment` tinyint(1) DEFAULT 0,
  `hold_expires_at` datetime DEFAULT NULL,

  PRIMARY KEY (`appointment_id`),
  KEY `idx_appointment_branch` (`branch_id`),
  KEY `idx_appointment_patient` (`patient_id`),
  KEY `idx_appointment_doctor` (`doctor_id`),
  KEY `idx_appointment_timeslots` (`doctor_timeslots_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 1.3 Table: appointment_payment
CREATE TABLE `appointment_payment` (
  `appointment_payments_id` bigint NOT NULL AUTO_INCREMENT,
  `branch_id` bigint DEFAULT NULL,
  `appointment_id` bigint DEFAULT NULL,
  `appt_payment_uid` varchar(32) DEFAULT NULL,
  `appy_payment_reference` text,
  `appy_payment_mode` text,
  `appy_type` varchar(20) DEFAULT NULL,
  `appy_payment_amount` decimal(10,2) DEFAULT NULL,
  `appy_payment_status` text,
  `appy_payment_transactionat` datetime DEFAULT NULL,
  `appy_refund_reference` text,
  `appy_refund_amount` decimal(10,2) DEFAULT NULL,
  `appy_refund_reason` text,
  `appy_refund_status` text,
  `appy_refund_status_failedreason` text,
  `appy_refund_transactionat` datetime DEFAULT NULL,

  `version` int DEFAULT 0,
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,

  PRIMARY KEY (`appointment_payments_id`),
  KEY `idx_appt_payment_branch` (`branch_id`),
  KEY `idx_appt_payment_appt` (`appointment_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 1.4 Table: appointment_refund
CREATE TABLE `appointment_refund` (
  `refund_id` bigint NOT NULL AUTO_INCREMENT,
  `refund_uid` varchar(32) NOT NULL,
  `appointment_id` bigint NOT NULL,
  `appt_payment_id` bigint NOT NULL,
  `facility_id` bigint NOT NULL,
  `refund_amount` decimal(12,2) NOT NULL,
  `refund_reason` varchar(500) DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `pg_refund_id` varchar(100) DEFAULT NULL,
  `pg_status` varchar(50) DEFAULT NULL,
  `pg_response_json` text,
  `attempts` int NOT NULL,
  `next_retry_at` datetime DEFAULT NULL,
  `last_attempted_at` datetime DEFAULT NULL,
  `processed_at` datetime DEFAULT NULL,
  `failed_reason` text,
  `initiated_by_staff_id` bigint DEFAULT NULL,
  `initiated_by_patient_id` bigint DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  `version` int NOT NULL DEFAULT 0,

  PRIMARY KEY (`refund_id`),
  UNIQUE KEY `uk_refund_uid` (`refund_uid`),
  KEY `idx_refund_status_retry` (`status`,`next_retry_at`),
  KEY `idx_refund_appt` (`appointment_id`),
  KEY `idx_refund_facility` (`facility_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 1.5 Table: appointment_meetings
CREATE TABLE `appointment_meetings` (
  `appointment_meetings_id` bigint NOT NULL AUTO_INCREMENT,
  `branch_id` bigint DEFAULT NULL,
  `appointment_id` bigint DEFAULT NULL,
  `aptm_meeting_url` text,
  `aptm_access_token` text,
  `aptm_meeting_start_scheduled` datetime DEFAULT NULL,
  `aptm_meeting_start_actual` datetime DEFAULT NULL,
  `aptm_meeting_end_actual` datetime DEFAULT NULL,
  `aptm_meeting_status` text,
  `aptm_meeting_duration` int DEFAULT NULL,
  `aptm_meeting_expiry` datetime DEFAULT NULL,
  `aptm_closed_by` text,
  `aptm_closure_reason` text,
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,

  PRIMARY KEY (`appointment_meetings_id`),
  KEY `idx_appt_meetings_branch` (`branch_id`),
  KEY `idx_appt_meetings_appt` (`appointment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 1.6 Table: appointment_notifications
CREATE TABLE `appointment_notifications` (
  `appointment_notification_id` bigint NOT NULL AUTO_INCREMENT,
  `branch_id` bigint DEFAULT NULL,
  `appointment_id` bigint DEFAULT NULL,
  `aptn_recipient_type` text,
  `aptn_recipient_id` text,
  `aptn_channel_type` text,
  `aptn_notification_type` text,
  `aptn_message_content` text,
  `aptn_reminder_flag` tinyint DEFAULT NULL,
  `aptn_reminder_type` text,
  `aptn_reminder_datetime` datetime DEFAULT NULL,
  `aptn_sent_status` text,
  `aptn_sent_datetime` datetime DEFAULT NULL,
  `aptn_error_message` text,
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,

  PRIMARY KEY (`appointment_notification_id`),
  KEY `idx_appt_notif_branch` (`branch_id`),
  KEY `idx_appt_notif_appt` (`appointment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 1.7 Table: appt_reschedule_history
CREATE TABLE `appt_reschedule_history` (
  `reschedule_history_id` bigint NOT NULL AUTO_INCREMENT,
  `appointment_id` bigint NOT NULL,

  -- Previous slot
  `prev_slot_id` bigint DEFAULT NULL,
  `prev_starts_at` datetime DEFAULT NULL,
  `prev_ends_at` datetime DEFAULT NULL,
  `prev_doctor_id` bigint DEFAULT NULL,

  -- New slot
  `new_slot_id` bigint DEFAULT NULL,
  `new_starts_at` datetime DEFAULT NULL,
  `new_ends_at` datetime DEFAULT NULL,
  `new_doctor_id` bigint DEFAULT NULL,

  -- Metadata
  `reschedule_reason` varchar(500) DEFAULT NULL,
  `rescheduled_by` bigint DEFAULT NULL,
  `rescheduled_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,

  PRIMARY KEY (`reschedule_history_id`),
  KEY `idx_reschedule_appt` (`appointment_id`),
  KEY `idx_reschedule_date` (`rescheduled_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;