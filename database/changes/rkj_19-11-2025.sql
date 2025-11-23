
-- Rename columns in staff_role table and removed username columns
ALTER TABLE `aryamba_clinical_mgmt`.`staff_role`
DROP COLUMN `updated_by_username`,
DROP COLUMN `created_by_username`,
CHANGE COLUMN `created_by_id` `created_by` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `updated_by_id` `updated_by` BIGINT NULL DEFAULT NULL ;


-- Modify blood_rh_factor columns to allow NULL values and Changed the ENUM values
ALTER TABLE patient MODIFY husband_blood_rh_factor ENUM('RH+','RH-') DEFAULT NULL;
ALTER TABLE patient MODIFY blood_rh_factor ENUM('RH+','RH-') DEFAULT NULL;


-- Remove appointments table since we have appointment table now
DROP TABLE `aryamba_clinical_mgmt`.`appointments`;



-- Create webpage table
CREATE TABLE webpage (
    webpage_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    facility_id BIGINT NOT NULL,
    webpage_slug VARCHAR(255) NOT NULL,
    title VARCHAR(255) NOT NULL,
    subtitle VARCHAR(255),
    content TEXT NOT NULL,
    created_at DATETIME NOT NULL,
    created_by BIGINT,
    updated_at DATETIME NOT NULL,
    updated_by BIGINT,
    UNIQUE KEY uk_webpage_facility_slug (facility_id, webpage_slug),
    KEY idx_webpage_facility_id (facility_id),
    CONSTRAINT fk_webpage_facility
        FOREIGN KEY (facility_id) REFERENCES facility (facility_id),
    CONSTRAINT fk_webpage_created_by
        FOREIGN KEY (created_by) REFERENCES facility_staff (staff_id),
    CONSTRAINT fk_webpage_updated_by
        FOREIGN KEY (updated_by) REFERENCES facility_staff (staff_id)
);

-- Remove the unused activated_at column
ALTER TABLE `aryamba_clinical_mgmt`.`staff_role`
DROP COLUMN `activated_at`;

-- Make branch_id nullable
ALTER TABLE `aryamba_clinical_mgmt`.`staff_role`
DROP FOREIGN KEY `fk_staff_role_branch`;
ALTER TABLE `aryamba_clinical_mgmt`.`staff_role`
CHANGE COLUMN `branch_id` `branch_id` BIGINT NULL ;
ALTER TABLE `aryamba_clinical_mgmt`.`staff_role`
ADD CONSTRAINT `fk_staff_role_branch`
  FOREIGN KEY (`branch_id`)
  REFERENCES `aryamba_clinical_mgmt`.`facility_branch` (`branch_id`);

-- Changed the description from TEXT to VARCHAR(255) and is_active to NOT NULL
ALTER TABLE `aryamba_clinical_mgmt`.`staff_role`
CHANGE COLUMN `description` `description` VARCHAR(255) NULL DEFAULT NULL ,
CHANGE COLUMN `is_active` `is_active` TINYINT(1) NOT NULL ;

-- Changed the description from TEXT to VARCHAR(255) and display_order to NOT NULL
ALTER TABLE `aryamba_clinical_mgmt`.`permission`
CHANGE COLUMN `description` `description` VARCHAR(255) NULL DEFAULT NULL ,
CHANGE COLUMN `display_order` `display_order` INT NOT NULL ;

-- Changed the display_order to NOT NULL
ALTER TABLE `aryamba_clinical_mgmt`.`permission_group`
CHANGE COLUMN `display_order` `display_order` INT NOT NULL ;


-- Make branch_id nullable in facility_staff table
ALTER TABLE `aryamba_clinical_mgmt`.`facility_staff`
DROP FOREIGN KEY `fk_facility_staff_branch`;
ALTER TABLE `aryamba_clinical_mgmt`.`facility_staff`
CHANGE COLUMN `branch_id` `branch_id` BIGINT NULL ;
ALTER TABLE `aryamba_clinical_mgmt`.`facility_staff`
ADD CONSTRAINT `fk_facility_staff_branch`
  FOREIGN KEY (`branch_id`)
  REFERENCES `aryamba_clinical_mgmt`.`facility_branch` (`branch_id`);

-- Removed unique constraints on email, username and fac_code in facility_staff table
-- This will be added back again when branch logic is confirmed
ALTER TABLE `aryamba_clinical_mgmt`.`facility_staff`
DROP INDEX `uk_facility_staff_fac_code` ,
DROP INDEX `uk_facility_staff_fac_branch_email` ,
DROP INDEX `uk_facility_staff_fac_branch_username` ;
;

-- Dropped staffCode since id only has proper format
ALTER TABLE `aryamba_clinical_mgmt`.`facility_staff`
DROP COLUMN `staff_code`;


-- Added teleconsultation_phone column and modified email and contact_number columns in facility table
ALTER TABLE `aryamba_clinical_mgmt`.`facility`
ADD COLUMN `teleconsultation_phone` VARCHAR(15) NULL AFTER `website`,
CHANGE COLUMN `email` `email` VARCHAR(60) NULL DEFAULT NULL AFTER `country`,
CHANGE COLUMN `contact_number` `phone` VARCHAR(15) NOT NULL ;

