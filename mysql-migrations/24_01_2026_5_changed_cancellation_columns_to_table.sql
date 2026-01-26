-- Change created_by and updated_by columns to VARCHAR in doctor_timeslots table

ALTER TABLE doctor_timeslots MODIFY created_by VARCHAR(50);
ALTER TABLE doctor_timeslots MODIFY updated_by VARCHAR(50);

-- Create appointment_cancellation table
CREATE TABLE `appointment_cancellation` (
  `appointment_cancellation_id` bigint NOT NULL AUTO_INCREMENT,
  `appointment_id` bigint NOT NULL,
  
  -- Cancellation Details
  `apcl_cancellation_reason` varchar(500),
  `apcl_cancelled_at` datetime NOT NULL,
  `apcl_is_system_initiated` tinyint(1) NOT NULL,
  `apcl_cancelled_by` varchar(50) DEFAULT NULL,
  `apcl_cancelled_by_user_type` varchar(20) DEFAULT NULL,

  -- Refund Policy & Calculation
  `apcl_refund_tier` varchar(30),
  `apcl_refund_percentage` int,
  `apcl_calculated_refund_amount` decimal(10,2),
  `apcl_final_refund_amount` decimal(10,2),
  `apcl_refund_amount_edited_reason` varchar(500) DEFAULT NULL,

  -- Refund Status & Logic
  `apcl_refund_status` varchar(30) NOT NULL,
  `apcl_refund_ineligible_reason` varchar(50) DEFAULT NULL,
  `apcl_refund_mode` varchar(20) DEFAULT NULL,
  `apcl_refund_notes` varchar(500) DEFAULT NULL,

  -- Standard Audit Fields
  `created_at` datetime NOT NULL,
  `created_by` varchar(50) DEFAULT NULL,
  `created_by_user_type` varchar(20) DEFAULT NULL,
  `updated_at` datetime NOT NULL,
  `updated_by` varchar(50) DEFAULT NULL,
  `updated_by_user_type` varchar(20) DEFAULT NULL,
  `version` int NOT NULL,

  PRIMARY KEY (`appointment_cancellation_id`),
  UNIQUE KEY `uk_apcl_appointment` (`appointment_id`),
  KEY `idx_apcl_status` (`apcl_refund_status`),
  CONSTRAINT `fk_apcl_appointment` FOREIGN KEY (`appointment_id`) REFERENCES `appointment` (`appointment_id`)
);

-- Change version column to INT in appointment table from bigint
ALTER TABLE `appointment` 
CHANGE COLUMN `version` `version` INT NOT NULL ;

-- Remove old cancellation columns from appointment table
ALTER TABLE `appointment` 
    DROP COLUMN `apts_cancelled_at`,
    DROP COLUMN `apts_cancellation_reason`,
    DROP COLUMN `apts_cancelled_by_id`,
    DROP COLUMN `apts_cancelled_by_user_type`,
    DROP COLUMN `apts_cancellation_reason_code`;
