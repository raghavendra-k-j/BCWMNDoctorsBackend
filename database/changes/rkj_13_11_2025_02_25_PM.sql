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



