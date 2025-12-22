-- Create onboarding_tokens table for managing onboarding tokens
CREATE TABLE IF NOT EXISTS onboarding_tokens (
    onboarding_token_id BIGINT AUTO_INCREMENT PRIMARY KEY,

    -- Logical IDs (Defaults removed)
    staff_id BIGINT,
    patient_id BIGINT,
    parent_token_id BIGINT,

    -- Security Tokens
    token VARCHAR(255) NOT NULL,
    email_token VARCHAR(255),

    -- Metadata and Expiry
    expires_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL,
    is_used BOOLEAN NOT NULL,

    -- CHECK CONSTRAINT: Ensures strictly one ID is present
    CONSTRAINT chk_token_owner CHECK (
        (staff_id IS NOT NULL AND patient_id IS NULL) OR
        (staff_id IS NULL AND patient_id IS NOT NULL)
    ),

    -- Indexes for performance
    INDEX idx_token (token),
    INDEX idx_staff (staff_id),
    INDEX idx_patient (patient_id)
);

-- Alter onboarding_tokens table to allow NULLs and add updated_at column
ALTER TABLE `onboarding_tokens`
ADD COLUMN `updated_at` DATETIME NULL AFTER `is_used`,
CHANGE COLUMN `token` `token` VARCHAR(255) NULL ,
CHANGE COLUMN `expires_at` `expires_at` DATETIME NULL ,
CHANGE COLUMN `created_at` `created_at` DATETIME NULL ,
CHANGE COLUMN `is_used` `is_used` TINYINT(1) NULL;

-- Alter facility_staff table to add is_init_password_changed column
ALTER TABLE `facility_staff`
    ADD COLUMN `is_init_password_changed` TINYINT(1)
    AFTER `fstf_password`;

-- Alter patient table to add phone and email verification columns
ALTER TABLE `patient`
    -- Placing phone verification after the primary phone field
    ADD COLUMN `pati_is_phone_verified` TINYINT(1)
    AFTER `pati_phone_primary`,

    ADD COLUMN `pati_phone_verified_at` DATETIME
    AFTER `pati_is_phone_verified`,

    -- Placing email verification after the email field
    ADD COLUMN `pati_is_email_verified` TINYINT(1)
    AFTER `pati_email`,

    ADD COLUMN `pati_email_verified_at` DATETIME
    AFTER `pati_is_email_verified`;

-- Alter rename TAC columns in patient table
ALTER TABLE.`patient`
CHANGE COLUMN `TAC_accepted` `tac_accepted` TINYINT(1) NULL DEFAULT NULL ,
CHANGE COLUMN `TAC_accepted_at` `tac_accepted_at` TIMESTAMP NULL DEFAULT NULL ;

-- Drop foreign keys and indexes from patient table to fix issues wrt data types
ALTER TABLE `patient`
DROP FOREIGN KEY `permission_group_facility_staff_updatedby`,
DROP FOREIGN KEY `permission_group_facility_staff_createdby`,
DROP FOREIGN KEY `permission_facility_staff_updatedby`,
DROP FOREIGN KEY `permission_facility_staff_createdby`,
DROP FOREIGN KEY `patient_facility_staff_updatedby`,
DROP FOREIGN KEY `patient_facility_staff_createdby`,
DROP FOREIGN KEY `fk_patient_facility_branch`;
ALTER TABLE `patient`
DROP INDEX `permission_group_facility_staff_updatedby` ,
DROP INDEX `permission_group_facility_staff_createdby` ,
DROP INDEX `fk_patient_facility_branch` ;
;

-- Alter patient table to allow NULLs in various columns
ALTER TABLE `patient`
CHANGE COLUMN `branch_id` `branch_id` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `pati_name` `pati_name` VARCHAR(100) NULL DEFAULT NULL ,
CHANGE COLUMN `pati_occupation` `pati_occupation` VARCHAR(50) NULL DEFAULT NULL ,
CHANGE COLUMN `pati_address_line_1` `pati_address_line_1` VARCHAR(100) NULL DEFAULT NULL ,
CHANGE COLUMN `pati_address_line_2` `pati_address_line_2` VARCHAR(100) NULL DEFAULT NULL ,
CHANGE COLUMN `pati_pincode` `pati_pincode` VARCHAR(10) NULL DEFAULT NULL ,
CHANGE COLUMN `pati_risk_factors` `pati_risk_factors` TEXT NULL DEFAULT NULL ,
CHANGE COLUMN `pati_basic_comments` `pati_basic_comments` TEXT NULL DEFAULT NULL ,
CHANGE COLUMN `pati_password_hash` `pati_password_hash` VARCHAR(255) NULL DEFAULT NULL ,
CHANGE COLUMN `pati_is_init_password_changed` `pati_is_init_password_changed` TINYINT(1) NULL DEFAULT NULL ,
CHANGE COLUMN `tac_accepted_at` `tac_accepted_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `activated_at` `activated_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `inactivated_at` `inactivated_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `inactivated_reason` `inactivated_reason` VARCHAR(150) NULL DEFAULT NULL ,
CHANGE COLUMN `created_by` `created_by` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `updated_by` `updated_by` BIGINT NULL DEFAULT NULL ;

-- Drop activated_at column from patient table
ALTER TABLE `patient`
DROP COLUMN `activated_at`;


-- Drop foreign keys and indexes from facility_staff table to fix issues wrt data types
ALTER TABLE `facility_staff`
DROP FOREIGN KEY `fk_facility_staff_staff_role`,
DROP FOREIGN KEY `facility_staff_id`,
DROP FOREIGN KEY `facility_staff_facility_branch`;
ALTER TABLE `facility_staff`
CHANGE COLUMN `facility_staff_id` `facility_staff_id` INT NOT NULL AUTO_INCREMENT FIRST,
DROP INDEX `fk_facility_staff_staff_role` ,
DROP INDEX `facility_staff_facility_branch` ,
DROP INDEX `facility_staff_id` ;
;

Operation failed: There was an error while applying the SQL script to the database.
Executing:
ALTER TABLE `wmn_dev`.`facility_staff`
CHANGE COLUMN `staff_role_id` `staff_role_id` BIGINT NULL DEFAULT NULL AFTER `branch_id`,
CHANGE COLUMN `fstf_is_email_verified` `fstf_is_email_verified` TINYINT(1) NULL DEFAULT NULL AFTER `fstf_email`,
CHANGE COLUMN `fstf_email_verified_at` `fstf_email_verified_at` DATETIME NULL DEFAULT NULL AFTER `fstf_is_email_verified`,
CHANGE COLUMN `fstf_is_mob_verified` `fstf_is_mobile_verified` TINYINT(1) NULL DEFAULT NULL AFTER `fstf_mobile`,
CHANGE COLUMN `fstf_mob_verified_at` `fstf_mobile_verified_at` DATETIME NULL DEFAULT NULL AFTER `fstf_is_mobile_verified`,
CHANGE COLUMN `facility_staff_id` `facility_staff_id` BIGINT NOT NULL AUTO_INCREMENT ,
CHANGE COLUMN `facility_id` `facility_id` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `branch_id` `branch_id` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `fstf_mobile_no` `fstf_mobile` VARCHAR(15) NULL DEFAULT NULL ,
CHANGE COLUMN `fstf_profile_photo` `fstf_profile_picture_url` VARCHAR(500) NULL DEFAULT NULL ,
CHANGE COLUMN `fstf_display_profilepic` `fstf_show_profile_picture` TINYINT(1) NULL DEFAULT NULL ,
CHANGE COLUMN `TAC_accepted` `tac_accepted` TINYINT(1) NULL DEFAULT NULL ,
CHANGE COLUMN `activated_at` `activated_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `inactivated_at` `inactivated_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `inactivated_reason` `inactivated_reason` VARCHAR(150) NULL DEFAULT NULL ,
CHANGE COLUMN `created_by` `created_by` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `updated_by` `updated_by` BIGINT NULL DEFAULT NULL ;


-- Drop activated_at column from facility_staff table
ALTER TABLE `facility_staff`
DROP COLUMN `activated_at`,
CHANGE COLUMN `TAC_accepted` `tac_accepted` TINYINT(1) NULL DEFAULT NULL ,
CHANGE COLUMN `inactivated_at` `inactivated_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `inactivated_reason` `inactivated_reason` VARCHAR(150) NULL DEFAULT NULL ,
CHANGE COLUMN `created_by` `created_by` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `updated_by` `updated_by` BIGINT NULL DEFAULT NULL ;

-- Alter facility_staff table to rename mobile verification columns
ALTER TABLE `facility_staff`
CHANGE COLUMN `fstf_is_mob_verified` `fstf_is_mobile_verified` TINYINT(1) NULL DEFAULT NULL ,
CHANGE COLUMN `fstf_mob_verified_at` `fstf_mobile_verified_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `tac_accepted_at` `tac_accepted_at` DATETIME NULL DEFAULT NULL ;

-- Alter facility_staff table to allow NULLs in various columns
ALTER TABLE `facility_staff`
CHANGE COLUMN `fstf_first_name` `fstf_first_name` VARCHAR(50) NULL DEFAULT NULL ,
CHANGE COLUMN `fstf_last_name` `fstf_last_name` VARCHAR(50) NULL DEFAULT NULL ,
CHANGE COLUMN `fstf_user_name` `fstf_user_name` VARCHAR(40) NULL DEFAULT NULL ,
CHANGE COLUMN `fstf_profile_photo` `fstf_profile_picture_url` VARCHAR(255) NULL DEFAULT NULL ,
CHANGE COLUMN `fstf_display_profilepic` `fstf_show_profile_picture` TINYINT(1) NULL DEFAULT NULL ;

-- Alter facility_staff table to allow NULLs in facility_id and branch_id columns
ALTER TABLE `facility_staff`
CHANGE COLUMN `facility_id` `facility_id` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `branch_id` `branch_id` BIGINT NULL DEFAULT NULL ;


-- Rename onboarding_tokens table to account_setup
-- 1. Rename the table
ALTER TABLE onboarding_tokens RENAME TO account_setup;

-- 2. Modify columns and add facility_id
ALTER TABLE account_setup
    CHANGE COLUMN onboarding_token_id account_setup_id bigint NOT NULL AUTO_INCREMENT,
    CHANGE COLUMN parent_token_id parent_setup_id bigint DEFAULT NULL,
    ADD COLUMN facility_id bigint DEFAULT NULL AFTER account_setup_id;

-- 3. Optional: Rename Indexes to match new table name for better maintainability
ALTER TABLE account_setup RENAME INDEX idx_token TO idx_account_setup_token;



-- Create verification_code table for managing OTPs and verification codes
CREATE TABLE `verification_code` (
  `verification_id` BIGINT NOT NULL AUTO_INCREMENT,
  `facility_id` BIGINT NOT NULL,
  `email` VARCHAR(60) DEFAULT NULL,
  `phone` VARCHAR(15) DEFAULT NULL,
  `otp_channel` VARCHAR(20) NOT NULL,
  `verification_intent` VARCHAR(50) NOT NULL,
  `code` VARCHAR(255) NOT NULL,
  `expires_at` DATETIME NOT NULL,
  `status` VARCHAR(20) NOT NULL,
  `ip_address` VARCHAR(45) DEFAULT NULL,
  `user_agent` TEXT DEFAULT NULL,
  `attempts` INT,
  `created_at` DATETIME,
  `updated_at` DATETIME,
  PRIMARY KEY (`verification_id`),
  KEY `idx_verification_email` (`email`),
  KEY `idx_verification_phone` (`phone`),
  KEY `idx_verification_facility` (`facility_id`),
  KEY `idx_verification_expires_status` (`expires_at`, `status`)
);

ALTER TABLE `verification_code`
CHANGE COLUMN `otp_channel` `phone_otp_channel` VARCHAR(20) NOT NULL;

CREATE TABLE `password_reset` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `facility_id` BIGINT NOT NULL,
  `staff_id` BIGINT,
  `patient_id` BIGINT,
  `email` VARCHAR(60),
  `phone` VARCHAR(15),
  `phone_otp_channel` VARCHAR(20),
  `code_hash` VARCHAR(255) NOT NULL,
  `expires_at` DATETIME NOT NULL,
  `status` VARCHAR(20) NOT NULL,
  `attempts` INT NOT NULL,
  `ip_address` VARCHAR(45),
  `user_agent` VARCHAR(500),
  `created_at` DATETIME NOT NULL,
  `updated_at` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT chk_password_reset_owner CHECK (
    (staff_id IS NOT NULL AND patient_id IS NULL) OR
    (staff_id IS NULL AND patient_id IS NOT NULL)
  ),
  KEY `idx_password_reset_facility` (`facility_id`),
  KEY `idx_password_reset_staff` (`staff_id`),
  KEY `idx_password_reset_patient` (`patient_id`),
  KEY `idx_password_reset_email` (`email`),
  KEY `idx_password_reset_phone` (`phone`),
  KEY `idx_password_reset_status` (`status`),
  KEY `idx_password_reset_ip_created` (`ip_address`, `created_at`)
);