-- 1. Modify facility_branch: Add AUTO_INCREMENT
SET foreign_key_checks=0;
ALTER TABLE `facility_branch`
CHANGE COLUMN `branch_id` `branch_id` INT NOT NULL AUTO_INCREMENT;
SET foreign_key_checks=1;

-- 2. Modify facility_staff: Change gender enum
ALTER TABLE `facility_staff`
CHANGE COLUMN `fstf_gender` `fstf_gender` ENUM('MALE', 'FEMALE') NULL DEFAULT NULL;

-- 3. Create Webpage Table
CREATE TABLE `webpage` (
    `webpage_id` BIGINT NOT NULL AUTO_INCREMENT,
    `facility_id` INT NOT NULL,
    `webpage_slug` VARCHAR(255) NOT NULL,
    `title` VARCHAR(255) NOT NULL,
    `subtitle` VARCHAR(255),
    `content` LONGTEXT NOT NULL,
    `created_at` DATETIME,
    `created_by` BIGINT,
    `updated_at` DATETIME,
    `updated_by` BIGINT,
    PRIMARY KEY (`webpage_id`),
    INDEX `idx_facility_id` (`facility_id`),
    INDEX `idx_webpage_slug` (`webpage_slug`),
    CONSTRAINT `fk_webpage_facility`
        FOREIGN KEY (`facility_id`)
        REFERENCES `facility`(`facility_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Modify facility_staff: Update email length
ALTER TABLE `facility_staff`
CHANGE COLUMN `fstf_email` `fstf_email` VARCHAR(60) NULL DEFAULT NULL;

-- 5. Create Clinical Category Master Table
CREATE TABLE clinical_category_master (
    clinical_category_id BIGINT NOT NULL AUTO_INCREMENT,
    cctm_type VARCHAR(50),
    cctm_name VARCHAR(50),
    PRIMARY KEY (clinical_category_id)
);

-- 6. Seed Clinical Category Master Table
INSERT INTO clinical_category_master (cctm_type, cctm_name) VALUES
('gynae',      'Gynae'),
('antenatal',  'Antenatal'),
('post-natal', 'Post-natal'),
('general',    'General');


-- 7. Seed Appointment Type Master Table
INSERT INTO appointment_type_master
(appointment_type_master_id, aptm_apt_type_name, aptm_description, is_active, activated_at, created_by, created_at, updated_at)
VALUES
(802, 'First-time', 'Initial consultation for new issues', 1, NOW(), 1, NOW(), NOW()),
(803, 'Follow-up', 'Routine follow-up on existing treatment', 1, NOW(), 1, NOW(), NOW()),
(804, 'Reports review', 'Consultation to review lab or scan results', 1, NOW(), 1, NOW(), NOW());


-- 8. Appointment Table Changes
ALTER TABLE appointment
    ADD COLUMN apts_consultation_mode VARCHAR(50) DEFAULT NULL AFTER apts_status,
    ADD COLUMN apts_clinical_category_id BIGINT DEFAULT NULL AFTER apts_consultation_mode;

-- 9. Drop Old Doctor Consultation Fee Table
SET foreign_key_checks=0;
DROP TABLE IF EXISTS `doctor_consultation_fee`;
SET foreign_key_checks=1;

-- 10. Re-Create Doctor Consultation Fee Table
CREATE TABLE `doctor_consultation_fee` (
  `doctor_consultation_fee_id` bigint NOT NULL AUTO_INCREMENT,
  `doctor_id` bigint DEFAULT NULL,
  `appointment_type_master_id` bigint DEFAULT NULL,
  `dcnf_fee_amount` decimal(10,2) DEFAULT NULL,
  `dcdf_min_amount` decimal(10,2) NOT NULL,
  `dcdf_max_amount` decimal(10,2) NOT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `inactivated_at` datetime DEFAULT NULL,
  `inactivated_reason` varchar(150) DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`doctor_consultation_fee_id`)
);


-- Modify Patient Table: Update blood group and Rh factor columns
ALTER TABLE `patient`
    MODIFY COLUMN `pati_blood_group` VARCHAR(5) DEFAULT NULL,
    MODIFY COLUMN `pati_blood_rh_factor` VARCHAR(5) DEFAULT NULL,
    MODIFY COLUMN `pati_husband_blood_group` VARCHAR(5) DEFAULT NULL,
    MODIFY COLUMN `pati_husband_blood_rh_factor` VARCHAR(5) DEFAULT NULL;


-- 12. Modify Appointment Table: Change appointment_id to AUTO_INCREMENT
ALTER TABLE `wmn_dev`.`appointment`
DROP FOREIGN KEY `fk_appointment_patient`,
DROP FOREIGN KEY `fk_appointment_facility_staff`,
DROP FOREIGN KEY `fk_appointment_facility_branch`,
DROP FOREIGN KEY `fk_appointment_doctor_timeslots`,
DROP FOREIGN KEY `appointment_facility_staff_updatedby`,
DROP FOREIGN KEY `appointment_facility_staff_createdby`;
ALTER TABLE `wmn_dev`.`appointment`
CHANGE COLUMN `appointment_id` `appointment_id` BIGINT NOT NULL AUTO_INCREMENT ,
DROP INDEX `appointment_facility_staff_updatedby` ,
DROP INDEX `appointment_facility_staff_createdby` ,
DROP INDEX `fk_appointment_patient` ,
DROP INDEX `fk_appointment_doctor_timeslots` ,
DROP INDEX `fk_appointment_facility_staff` ,
DROP INDEX `fk_appointment_facility_branch` ;
;


-- DROP all the appointment foreign keys and indexes again to ensure clean state
ALTER TABLE `wmn_dev`.`appointment`
DROP INDEX `appointment_facility_staff_updatedby` ,
DROP INDEX `appointment_facility_staff_createdby` ,
DROP INDEX `fk_appointment_patient` ,
DROP INDEX `fk_appointment_doctor_timeslots` ,
DROP INDEX `fk_appointment_facility_staff` ,
DROP INDEX `fk_appointment_facility_branch` ;
;


-- DROP all the appointment_meetings foreign keys and indexes to allow modification
ALTER TABLE `wmn_dev`.`appointment_meetings`
DROP FOREIGN KEY `appointment_meetings_facility_staff_updatedby`,
DROP FOREIGN KEY `appointment_meetings_facility_staff_createdby`,
DROP FOREIGN KEY `appointment_meetings_facility_branch`,
DROP FOREIGN KEY `appointment_meetings_appointment`;
ALTER TABLE `wmn_dev`.`appointment_meetings`
DROP INDEX `appointment_meetings_facility_staff_updatedby` ,
DROP INDEX `appointment_meetings_facility_staff_createdby` ,
DROP INDEX `appointment_meetings_appointment` ,
DROP INDEX `appointment_meetings_facility_branch` ;
;



-- DROP all the appointment_notifications foreign keys and indexes to allow modification
ALTER TABLE `wmn_dev`.`appointment_notifications`
DROP FOREIGN KEY `fk_appointment_notifications_appointment`,
DROP FOREIGN KEY `appointment_notifications_facility_staff_updatedby`,
DROP FOREIGN KEY `appointment_notifications_facility_staff_createdby`,
DROP FOREIGN KEY `appointment_notifications_facility_branch`;
ALTER TABLE `wmn_dev`.`appointment_notifications`
DROP INDEX `appointment_notifications_facility_staff_updatedby` ,
DROP INDEX `appointment_notifications_facility_staff_createdby` ,
DROP INDEX `appointment_notifications_appointment` ,
DROP INDEX `appointment_notifications_facility_branch` ;
;

-- DROP all the appointment_payment foreign keys and indexes to allow modification
ALTER TABLE `wmn_dev`.`appointment_payment`
DROP FOREIGN KEY `fk_appointment_payment_facility_branch`,
DROP FOREIGN KEY `fk_appointment_payment_appointment`,
DROP FOREIGN KEY `appointment_payment_facility_staff_updatedby`,
DROP FOREIGN KEY `appointment_payment_facility_staff_createdby`;
ALTER TABLE `wmn_dev`.`appointment_payment`
DROP INDEX `appointment_payment_facility_staff_updatedby` ,
DROP INDEX `appointment_payment_facility_staff_createdby` ,
DROP INDEX `fk_appointment_payment_appointment` ,
DROP INDEX `fk_appointment_payment_facility_branch` ;
;

-- DROP all the patient_uploaded_report foreign keys and indexes to allow modification
ALTER TABLE `wmn_dev`.`patient_uploaded_report`
DROP FOREIGN KEY `fk_patient_uploaded_report_appointment`;
ALTER TABLE `wmn_dev`.`patient_uploaded_report`
DROP INDEX `fk_patient_uploaded_report_appointment` ;
;


-- DROP all the visit_history foreign keys and indexes to allow modification
ALTER TABLE `wmn_dev`.`visit_history`
DROP FOREIGN KEY `fk_visit_history_appointment`;
ALTER TABLE `wmn_dev`.`visit_history`
DROP INDEX `fk_visit_history_appointment` ;
;

-- DROP all the appt_meeting foreign keys and indexes to allow modification
ALTER TABLE `wmn_dev`.`appt_meeting`
DROP FOREIGN KEY `fk_appt_meeting_appointment`;
ALTER TABLE `wmn_dev`.`appt_meeting`
DROP INDEX `uk_appt_meeting_appt_id` ;
;


-- 13. Modify Appointment Table: Drop unused columns and change others
ALTER TABLE `wmn_dev`.`appointment`
DROP COLUMN `inactivated_reason`,
DROP COLUMN `inactivated_at`,
DROP COLUMN `activated_at`,
DROP COLUMN `is_active`,
DROP COLUMN `apts_meeting_expiry`,
DROP COLUMN `apts_access_token`,
DROP COLUMN `apts_meeting_link`,
DROP COLUMN `apts_discount`,
DROP COLUMN `apts_fee_collected`,
DROP COLUMN `apts_date`,
ADD COLUMN `facility_id` BIGINT NULL AFTER `appointment_id`,
ADD COLUMN `apts_cancelled_at` DATETIME NULL AFTER `apts_notes`,
ADD COLUMN `apts_cancellation_reason` TEXT NULL AFTER `apts_cancelled_at`,
CHANGE COLUMN `doctor_timeslots_id` `doctor_timeslots_id` BIGINT NULL AFTER `doctor_id`,
CHANGE COLUMN `apts_code` `apts_code` VARCHAR(20) NULL DEFAULT NULL AFTER `doctor_timeslots_id`,
CHANGE COLUMN `apts_payment_status` `apts_payment_status` ENUM('INITIATED', 'PROCESSING', 'SUCCESS', 'FAILED', 'CANCELLED') NULL DEFAULT NULL AFTER `apts_status`,
CHANGE COLUMN `apts_payment_reference` `apts_payment_id` BIGINT NULL DEFAULT NULL AFTER `apts_payment_status`,
CHANGE COLUMN `apts_total_amount` `apts_total_amount` DECIMAL(10,2) NULL DEFAULT NULL AFTER `apts_payment_id`,
CHANGE COLUMN `apts_meeting_id` `apts_meeting_id` BIGINT NULL DEFAULT NULL AFTER `apts_total_amount`,
CHANGE COLUMN `apts_consultation_type` `apts_appt_type_id` INT NULL DEFAULT NULL AFTER `apts_clinical_category_id`,
CHANGE COLUMN `appointment_id` `appointment_id` BIGINT NOT NULL AUTO_INCREMENT ,
CHANGE COLUMN `branch_id` `branch_id` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `patient_id` `patient_id` BIGINT NULL ,
CHANGE COLUMN `doctor_id` `doctor_id` BIGINT NULL ,
CHANGE COLUMN `apts_start` `apts_starts_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `apts_end` `apts_ends_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `apts_status` `apts_status` ENUM('DRAFT', 'TENTATIVE', 'CONFIRMED', 'COMPLETED', 'CANCELLED') NULL DEFAULT NULL ,
CHANGE COLUMN `apts_consultation_mode` `apts_consultation_mode` ENUM('ONLINE', 'OFFLINE') NULL DEFAULT NULL ,
CHANGE COLUMN `apts_clinical_category_id` `apts_clinical_category_id` INT NULL DEFAULT NULL ,
CHANGE COLUMN `apts_symptoms` `apts_symptoms` TEXT NULL DEFAULT NULL ,
CHANGE COLUMN `created_by` `created_by` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `updated_by` `updated_by` BIGINT NULL DEFAULT NULL ;

-- 14. Further Modify Appointment Table: Add cancellation columns and rename code column
ALTER TABLE `wmn_dev`.`appointment`
ADD COLUMN `apts_cancelled_by_patient_id` BIGINT NULL AFTER `apts_cancellation_reason`,
ADD COLUMN `apts_cancelled_by_staff_id` BIGINT NULL AFTER `apts_cancelled_by_patient_id`,
CHANGE COLUMN `apts_code` `appointment_code` VARCHAR(20) NULL DEFAULT NULL ;

-- 15. Add Version Column to Appointment Table
ALTER TABLE `wmn_dev`.`appointment`
ADD COLUMN `version` BIGINT NULL AFTER `updated_at`;


-- 16. Add Appointment Date Column to Appointment Table
ALTER TABLE `wmn_dev`.`appointment`
ADD COLUMN `apts_date` DATE NULL AFTER `apts_uid`;


-- 17. DROP all the doctor_timeslots foreign keys and indexes to allow modification
ALTER TABLE `wmn_dev`.`doctor_timeslots`
DROP FOREIGN KEY `fk_doctor_timeslots_doctor_availability`,
DROP FOREIGN KEY `doctor_timeslots_fee_facility_staff_updatedby`,
DROP FOREIGN KEY `doctor_timeslots_fee_facility_staff_createdby`,
DROP FOREIGN KEY `doctor_timeslots_facility_branch`,
DROP FOREIGN KEY `doctor_timeslots_facility`;
ALTER TABLE `wmn_dev`.`doctor_timeslots`
DROP INDEX `fk_doctor_timeslots_doctor_availability` ,
DROP INDEX `doctor_timeslots_fee_facility_staff_updatedby` ,
DROP INDEX `doctor_timeslots_fee_facility_staff_createdby` ,
DROP INDEX `doctor_timeslots_facility_branch` ,
DROP INDEX `doctor_timeslots_facility` ;
;

-- 17. Modify Doctor Timeslots Table: Change columns to allow NULLs
ALTER TABLE `wmn_dev`.`doctor_timeslots`
CHANGE COLUMN `facility_id` `facility_id` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `branch_id` `branch_id` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `doctor_timeslots_id` `doctor_timeslots_id` BIGINT NOT NULL AUTO_INCREMENT ,
CHANGE COLUMN `doctor_availability_id` `doctor_availability_id` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `doctor_id` `doctor_id` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `dtsl_slot_date` `dtsl_slot_date` DATE NULL DEFAULT NULL ;

-- 18. Modify Doctor Timeslots Table: Drop activated_at and add version
ALTER TABLE `wmn_dev`.`doctor_timeslots`
DROP COLUMN `activated_at`,
CHANGE COLUMN `doctor_timeslots_id` `doctor_timeslots_id` BIGINT NOT NULL AUTO_INCREMENT FIRST,
CHANGE COLUMN `version` `version` BIGINT NULL DEFAULT NULL AFTER `updated_at`,
CHANGE COLUMN `inactivated_at` `inactivated_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `inactivated_reason` `inactivated_reason` VARCHAR(150) NULL DEFAULT NULL ,
CHANGE COLUMN `created_by` `created_by` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `updated_by` `updated_by` BIGINT NULL DEFAULT NULL ;

-- 19. Remove cctm_type column from clinical_category_master table
ALTER TABLE `clinical_category_master`
DROP COLUMN `cctm_type`;


