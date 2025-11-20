-- Remove unique index to fix other column
ALTER TABLE `patient`
DROP INDEX `uk_patient_facility_branch_email`;


-- Remove the relations to fix other column
ALTER TABLE `facility_doctor`
DROP FOREIGN KEY `fk_facility_doctor_staff`;
ALTER TABLE `facility_doctor`
DROP INDEX `idx_facility_doctor_staff_id` ;
;

-- Fix the columns as per new schema in doctor table
ALTER TABLE `facility_doctor`
DROP COLUMN `updated_by_username`,
DROP COLUMN `created_by_username`,
DROP COLUMN `join_date`,
DROP COLUMN `branch_id`,
DROP COLUMN `facility_id`,
DROP COLUMN `id`,
CHANGE COLUMN `speciality` `speciality` VARCHAR(150) NULL ,
CHANGE COLUMN `created_by_id` `created_by` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `updated_by_id` `updated_by` BIGINT NULL DEFAULT NULL ,
DROP PRIMARY KEY,
ADD PRIMARY KEY (`staff_id`),
DROP INDEX `idx_facility_doctor_branch_id` ,
DROP INDEX `idx_facility_doctor_facility_id` ;
;


-- Fix the columns as per new schema in staff table
ALTER TABLE `facility_staff`
DROP COLUMN `updated_by_username`,
DROP COLUMN `created_by_username`,
DROP COLUMN `activated_at`,
DROP COLUMN `uid`,
ADD COLUMN `tac_accepted_at` TINYINT(1) NULL AFTER `tac_accept`,
CHANGE COLUMN `id` `staff_id` BIGINT NOT NULL AUTO_INCREMENT ,
CHANGE COLUMN `code` `staff_code` VARCHAR(32) NULL DEFAULT NULL ,
CHANGE COLUMN `user_tac_accept` `tac_accept` TINYINT(1) NULL DEFAULT NULL ,
CHANGE COLUMN `created_by_id` `created_by` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `updated_by_id` `updated_by` BIGINT NULL DEFAULT NULL ,
DROP INDEX `uk_facility_staff_uid` ;
;


-- Recreate the relations with fixed columns
ALTER TABLE `facility_doctor`
ADD CONSTRAINT `fk_facility_doctor_staff`
  FOREIGN KEY (`staff_id`)
  REFERENCES `facility_staff` (`staff_id`)
  ON DELETE CASCADE
  ON UPDATE CASCADE;


CREATE TABLE `doctor_slot` (
  `slot_id` BIGINT NOT NULL AUTO_INCREMENT,
  `doctor_id` BIGINT NOT NULL,
  `starts_at` DATETIME NOT NULL,
  `ends_at` DATETIME NOT NULL,
  `status` VARCHAR(50) NOT NULL,
  `created_at` DATETIME NOT NULL,
  `created_by` BIGINT DEFAULT NULL,
  `updated_at` DATETIME NOT NULL,
  `updated_by` BIGINT DEFAULT NULL,
  PRIMARY KEY (`slot_id`),
  KEY `idx_doctor_slot_doctor_id` (`doctor_id`),
  KEY `idx_doctor_slot_doctor_id_starts_at` (`doctor_id`, `starts_at`),
  CONSTRAINT `fk_doctor_slot_doctor` FOREIGN KEY (`doctor_id`)
    REFERENCES `facility_doctor` (`staff_id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE,
  CONSTRAINT `fk_doctor_slot_created_by` FOREIGN KEY (`created_by`)
    REFERENCES `facility_staff` (`staff_id`)
    ON DELETE SET NULL
    ON UPDATE CASCADE,
  CONSTRAINT `fk_doctor_slot_updated_by` FOREIGN KEY (`updated_by`)
    REFERENCES `facility_staff` (`staff_id`)
    ON DELETE SET NULL
    ON UPDATE CASCADE
);

ALTER TABLE `doctor_slot`
ADD COLUMN `version` INT NOT NULL DEFAULT 0 AFTER `updated_by`;

ALTER TABLE facility_staff
  CHANGE COLUMN tac_accept tac_accepted TINYINT(1),
  MODIFY COLUMN tac_accepted_at DATETIME NULL;


ALTER TABLE facility_staff
  MODIFY COLUMN tac_accepted TINYINT(1);


CREATE TABLE `appointment` (
  `appt_id` BIGINT NOT NULL AUTO_INCREMENT,
  `appt_code` VARCHAR(32) NOT NULL,
  `appt_uid` VARCHAR(32) NOT NULL,
  `doctor_id` BIGINT NOT NULL,
  `patient_id` BIGINT NOT NULL,
  `slot_id` BIGINT NOT NULL,
  `status` VARCHAR(50) NOT NULL,
  `total_amount` DECIMAL(10,2) NOT NULL,
  `appt_payment_id` BIGINT NULL,
  `consultation_type` VARCHAR(50) NOT NULL,
  `reason` VARCHAR(500) NOT NULL,
  `symptoms` VARCHAR(500) NULL,
  `notes` TEXT NULL,
  `created_at` DATETIME NOT NULL,
  `created_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL,
  `version` INT NOT NULL,
  PRIMARY KEY (`appt_id`),
  UNIQUE KEY `uk_appointment_code` (`appt_code`),
  KEY `idx_appointment_doctor_id` (`doctor_id`),
  KEY `idx_appointment_patient_id` (`patient_id`),
  KEY `idx_appointment_slot_id` (`slot_id`),
  KEY `idx_appointment_payment_id` (`payment_id`),
  KEY `idx_appointment_status` (`status`),
  KEY `idx_appointment_created_at` (`created_at`),
  CONSTRAINT `fk_appointment_doctor` FOREIGN KEY (`doctor_id`)
    REFERENCES `facility_doctor` (`staff_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_appointment_patient` FOREIGN KEY (`patient_id`)
    REFERENCES `patient` (`patient_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_appointment_slot` FOREIGN KEY (`slot_id`)
    REFERENCES `doctor_slot` (`slot_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_appointment_created_by` FOREIGN KEY (`created_by`)
    REFERENCES `facility_staff` (`staff_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT
);


CREATE TABLE `appt_payment` (
  `appt_payment_id` BIGINT NOT NULL AUTO_INCREMENT,
  `appt_payment_uid` VARCHAR(32) NOT NULL,
  `appt_id` BIGINT NOT NULL,
  `status` VARCHAR(50) NOT NULL,
  `total_amount` DECIMAL(10,2) NOT NULL,
  `pg_ref_id` VARCHAR(255) NULL,
  `created_at` DATETIME NOT NULL,
  `created_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL,
  `version` INT NOT NULL,
  PRIMARY KEY (`appt_payment_id`),
  UNIQUE KEY `uk_appt_payment_appt_id` (`appt_id`),
  KEY `idx_appt_payment_status` (`status`),
  KEY `idx_appt_payment_pg_ref_id` (`pg_ref_id`),
  KEY `idx_appt_payment_created_at` (`created_at`),
  CONSTRAINT `fk_appt_payment_appointment` FOREIGN KEY (`appt_id`)
    REFERENCES `appointment` (`appt_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_appt_payment_created_by` FOREIGN KEY (`created_by`)
    REFERENCES `facility_staff` (`staff_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT
);


-- 15-11-2025: Working on Appointment Management module

-- 1. Create the `appointment` table without payment FK/index
CREATE TABLE `appointment` (
  `appt_id` BIGINT NOT NULL AUTO_INCREMENT,
  `appt_code` VARCHAR(32) NOT NULL,
  `appt_uid` VARCHAR(32) NOT NULL,
  `doctor_id` BIGINT NOT NULL,
  `patient_id` BIGINT NOT NULL,
  `slot_id` BIGINT NOT NULL,
  `status` VARCHAR(50) NOT NULL,
  `total_amount` DECIMAL(10,2) NOT NULL,
  `appt_payment_id` BIGINT NULL,
  `consultation_type` VARCHAR(50) NOT NULL,
  `reason` VARCHAR(500) NOT NULL,
  `symptoms` VARCHAR(500) NULL,
  `notes` TEXT NULL,
  `created_at` DATETIME NOT NULL,
  `created_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL,
  `version` INT NOT NULL,
  PRIMARY KEY (`appt_id`),
  UNIQUE KEY `uk_appointment_code` (`appt_code`),
  UNIQUE KEY `uk_appointment_uid` (`appt_uid`),
  KEY `idx_appointment_doctor_id` (`doctor_id`),
  KEY `idx_appointment_patient_id` (`patient_id`),
  KEY `idx_appointment_slot_id` (`slot_id`),
  KEY `idx_appointment_status` (`status`),
  KEY `idx_appointment_created_at` (`created_at`),
  CONSTRAINT `fk_appointment_doctor` FOREIGN KEY (`doctor_id`)
    REFERENCES `facility_doctor` (`staff_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_appointment_patient` FOREIGN KEY (`patient_id`)
    REFERENCES `patient` (`patient_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_appointment_slot` FOREIGN KEY (`slot_id`)
    REFERENCES `doctor_slot` (`slot_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_appointment_created_by` FOREIGN KEY (`created_by`)
    REFERENCES `facility_staff` (`staff_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT
);

-- 2. Create the `appt_payment` table right after
CREATE TABLE `appt_payment` (
  `appt_payment_id` BIGINT NOT NULL AUTO_INCREMENT,
  `appt_payment_uid` VARCHAR(32) NOT NULL,
  `appt_id` BIGINT NOT NULL,
  `status` VARCHAR(50) NOT NULL,
  `total_amount` DECIMAL(10,2) NOT NULL,
  `pg_ref_id` VARCHAR(255) NULL,
  `created_at` DATETIME NOT NULL,
  `created_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL,
  `version` INT NOT NULL,
  PRIMARY KEY (`appt_payment_id`),
  UNIQUE KEY `uk_appt_payment_uid` (`appt_payment_uid`),
  UNIQUE KEY `uk_appt_payment_appt_id` (`appt_id`),
  KEY `idx_appt_payment_status` (`status`),
  KEY `idx_appt_payment_pg_ref_id` (`pg_ref_id`),
  KEY `idx_appt_payment_created_at` (`created_at`),
  CONSTRAINT `fk_appt_payment_appointment` FOREIGN KEY (`appt_id`)
    REFERENCES `appointment` (`appt_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_appt_payment_created_by` FOREIGN KEY (`created_by`)
    REFERENCES `facility_staff` (`staff_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT
);

-- 3. Add the index and FK for appt_payment on appointment after both tables exist
ALTER TABLE `appointment`
ADD KEY `idx_appointment_payment_id` (`appt_payment_id`);

ALTER TABLE `appointment`
ADD CONSTRAINT `fk_appointment_payment` FOREIGN KEY (`appt_payment_id`)
  REFERENCES `appt_payment` (`appt_payment_id`)
  ON DELETE RESTRICT
  ON UPDATE RESTRICT;


-- Create the `doctor_fee` table to store fees per doctor
CREATE TABLE `doctor_fee` (
  `fee_id` BIGINT NOT NULL AUTO_INCREMENT,
  `doctor_id` BIGINT NOT NULL,
  `fee_type` VARCHAR(50) NOT NULL,
  `amount` DECIMAL(10,2) NOT NULL,
  `is_custom` TINYINT(1) NOT NULL,
  `min_amount` DECIMAL(10,2) NULL,
  `max_amount` DECIMAL(10,2) NULL,
  `display_order` INT NOT NULL,
  `is_default` TINYINT(1) NOT NULL,
  `is_active` TINYINT(1) NOT NULL,
  `inactivated_at` DATETIME NULL,
  `inactivated_reason` VARCHAR(150) NULL,
  `created_at` DATETIME NOT NULL,
  `created_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL,
  `updated_by` BIGINT NULL,
  PRIMARY KEY (`fee_id`),
  KEY `idx_doctor_fee_doctor_id` (`doctor_id`),
  CONSTRAINT `fk_doctor_fee_doctor` FOREIGN KEY (`doctor_id`)
    REFERENCES `facility_doctor` (`staff_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_doctor_fee_created_by` FOREIGN KEY (`created_by`)
    REFERENCES `facility_staff` (`staff_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_doctor_fee_updated_by` FOREIGN KEY (`updated_by`)
    REFERENCES `facility_staff` (`staff_id`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT
    );





-- 19-11-2025: Modified Patient Table as in the excel sheet
ALTER TABLE `patient`
DROP COLUMN `activated_at`,
DROP COLUMN `allergies`,
DROP COLUMN `weight`,
DROP COLUMN `height`,
CHANGE COLUMN `profile_picture_url` `profile_picture_url` VARCHAR(255) NULL DEFAULT NULL AFTER `email`,
CHANGE COLUMN `occupation` `occupation` VARCHAR(100) NULL DEFAULT NULL AFTER `profile_picture_url`,
CHANGE COLUMN `comments` `basic_comments` TEXT NULL DEFAULT NULL ,
CHANGE COLUMN `consultant_incharge` `consultant_incharge` VARCHAR(100) NULL DEFAULT NULL ;


ALTER TABLE `patient`
ADD COLUMN `has_risks` TINYINT NULL AFTER `basic_comments`,
CHANGE COLUMN `blood_group` `blood_group` ENUM('A', 'B', 'AB', 'O') NULL DEFAULT NULL AFTER `husband_blood_rh_factor`,
CHANGE COLUMN `blood_rh_factor` `blood_rh_factor` ENUM('Positive', 'Negative') NULL DEFAULT NULL AFTER `blood_group`,
CHANGE COLUMN `basic_comments` `basic_comments` TEXT NULL DEFAULT NULL AFTER `plan_of_management`,
CHANGE COLUMN `menstrual_cycle` `menstrual_cycle` TINYINT NULL DEFAULT NULL AFTER `has_risks`,
CHANGE COLUMN `emergency_contact_name` `emergency_contact_name` VARCHAR(100) NULL DEFAULT NULL AFTER `consultant_incharge`,
CHANGE COLUMN `emergency_contact_relationship` `emergency_contact_relationship` VARCHAR(50) NULL DEFAULT NULL AFTER `emergency_contact_name`,
CHANGE COLUMN `emergency_contact_phone` `emergency_contact_phone` VARCHAR(15) NULL DEFAULT NULL AFTER `emergency_contact_relationship`;


ALTER TABLE `patient`
CHANGE COLUMN `husband_blood_rh_factor` `husband_blood_rh_factor` ENUM('POSITIVE', 'NEGATIVE') NULL DEFAULT NULL ,
CHANGE COLUMN `blood_rh_factor` `blood_rh_factor` ENUM('POSITIVE', 'NEGATIVE') NULL DEFAULT NULL ,
CHANGE COLUMN `pregnancy_status` `pregnancy_status` VARCHAR(50) NULL DEFAULT NULL ,
CHANGE COLUMN `menstrual_cycle` `menstrual_cycle` VARCHAR(50) NULL DEFAULT NULL ;

ALTER TABLE `patient`
CHANGE COLUMN `menstrual_cycle` `menstrual_cycle` VARCHAR(50) NULL DEFAULT NULL AFTER `blood_rh_factor`,
CHANGE COLUMN `has_risks` `has_risks` TINYINT NULL DEFAULT NULL AFTER `basic_comments`;

ALTER TABLE `patient`
CHANGE COLUMN `whatsapp_number` `whatsapp_no` VARCHAR(15) NULL DEFAULT NULL ;

ALTER TABLE `facility_staff`
CHANGE COLUMN `gender` `gender` ENUM('MALE', 'FEMALE', 'OTHER') NOT NULL ;

