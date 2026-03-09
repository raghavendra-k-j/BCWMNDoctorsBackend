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



-- Remove password change tracking column from patient table
ALTER TABLE `patient`
DROP COLUMN `pati_is_init_password_changed`;

-- Add account setup and onboarding completion columns to patient and facility_staff tables
ALTER TABLE `patient`
ADD COLUMN `account_setup_completed` TINYINT NULL DEFAULT NULL AFTER `tac_accepted_at`,
ADD COLUMN `onboarding_completed` TINYINT NULL DEFAULT NULL AFTER `account_setup_completed`;



ALTER TABLE `facility_staff`
ADD COLUMN `account_setup_completed` TINYINT NULL AFTER `tac_accepted_at`,
ADD COLUMN `onboarding_completed` TINYINT NULL AFTER `account_setup_completed`;


-- Update account_setup_completed and onboarding_completed for existing records in patient table to FALSE (0)
SET SQL_SAFE_UPDATES = 0;
UPDATE `patient`
SET `account_setup_completed` = 0,
    `onboarding_completed` = 0
WHERE `account_setup_completed` IS NULL
  AND `onboarding_completed` IS NULL;

-- Update account_setup_completed and onboarding_completed for existing records in facility_staff table to FALSE (0)
UPDATE `facility_staff`
SET `account_setup_completed` = 0,
    `onboarding_completed` = 0
WHERE `account_setup_completed` IS NULL
  AND `onboarding_completed` IS NULL;


SET SQL_SAFE_UPDATES = 1;


CREATE TABLE verification (
    verification_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    facility_id BIGINT NOT NULL,
    staff_id BIGINT,
    patient_id BIGINT,
    intent VARCHAR(50) NOT NULL,
    email VARCHAR(60),
    phone VARCHAR(15),
    phone_otp_channel VARCHAR(20),
    code_hash VARCHAR(255) NOT NULL,
    expires_at DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL,
    attempts INT NOT NULL,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,

    INDEX idx_verification_facility_staff (facility_id, staff_id),
    INDEX idx_verification_facility_patient (facility_id, patient_id),
    INDEX idx_verification_ip_created (ip_address, created_at),
    INDEX idx_verification_email_created (email, created_at),
    INDEX idx_verification_phone_created (phone, created_at),
    INDEX idx_verification_status (status)
);


-- Added to capture the doctor profile completion status instead of computing on the fly
ALTER TABLE `doctor_details`
ADD COLUMN `ddet_doctor_profile_completed` TINYINT NULL AFTER `ddet_digital_signature_url`;


-- Removed to use the same token for all channels
ALTER TABLE `account_setup`
DROP COLUMN `email_token`;

-- Removed is_used column and added created_by and updated_by columns
ALTER TABLE `account_setup`
DROP COLUMN `is_used`,
ADD COLUMN `created_by` BIGINT NULL AFTER `expires_at`,
ADD COLUMN `updated_by` BIGINT NULL AFTER `created_at`;


-- Create messaging_template table for storing message templates for all channels
-- This may be separated into multiple tables in the future based on channel types
CREATE TABLE messaging_template (
    template_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    facility_id BIGINT NULL,
    template_key VARCHAR(120) NOT NULL,
    subject TEXT NULL,
    content TEXT NOT NULL,
    UNIQUE KEY uk_facility_template (facility_id, template_key),
    INDEX idx_template_key (template_key)
);

-- Create legal_document and legal_document_acceptance tables
CREATE TABLE legal_document (
    document_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    facility_id BIGINT NOT NULL,
    document_key VARCHAR(60) NOT NULL,
    title VARCHAR(255) NOT NULL,
    revision_no INT NOT NULL,
    content LONGTEXT NOT NULL,
    applies_to VARCHAR(20) NOT NULL,
    is_active TINYINT(1) NOT NULL,
    effective_from DATETIME NULL,
    created_by BIGINT NULL,
    created_at DATETIME NULL,
    updated_by BIGINT NULL,
    updated_at DATETIME NULL,
    UNIQUE KEY uk_legal_doc_key_rev (facility_id, document_key, revision_no)
);

CREATE TABLE legal_document_acceptance (
    acceptance_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_id BIGINT NOT NULL,
    staff_id BIGINT NULL,
    patient_id BIGINT NULL,
    accepted_at DATETIME NOT NULL
);



-- Add consent acceptance tracking columns to facility_staff table
ALTER TABLE `facility_staff`
ADD COLUMN `consent_accepted_version` INT NULL AFTER `tac_accepted_at`,
ADD COLUMN `consent_accepted_at` DATETIME NULL AFTER `consent_accepted_version`;


-- Add consent acceptance tracking columns to patient table
ALTER TABLE `patient`
ADD COLUMN `consent_accepted_version` INT NULL AFTER `tac_accepted_at`,
ADD COLUMN `consent_accepted_at` DATETIME NULL AFTER `consent_accepted_version`;

-- Rename is_init_password_changed column in facility_staff table
ALTER TABLE `facility_staff`
CHANGE COLUMN `is_init_password_changed` `fstf_initial_password_changed` TINYINT(1) NULL DEFAULT NULL ;

-- Rename is_init_password_changed column in patient table
ALTER TABLE `wmn_dev`.`patient`
ADD COLUMN `pati_init_password_changed` TINYINT NULL AFTER `pati_password_hash`;

-- Rename fstf_initial_password_changed to fstf_init_password_changed in facility_staff table
ALTER TABLE `facility_staff`
CHANGE COLUMN `fstf_initial_password_changed` `fstf_init_password_changed` TINYINT(1) NULL DEFAULT NULL;

-- Add page_version column to webpage table for version tracking
ALTER TABLE `webpage`
ADD COLUMN `page_version` INT NOT NULL DEFAULT 1 AFTER `webpage_slug`;


-- Create user_password table for passwords, tokens, and related data
CREATE TABLE user_password (
    password_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_type VARCHAR(20) NOT NULL,
    staff_id BIGINT,
    patient_id BIGINT,
    password_type VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL,
    expires_at DATETIME NOT NULL,
    is_active BOOLEAN NOT NULL
);


-- 1. Drop existing constraints
ALTER TABLE `doctor_details`
DROP FOREIGN KEY `doctor_details_facility_staff_createdby`,
DROP FOREIGN KEY `doctor_details_facility_staff_updatedby`;

-- 2. Modify columns (Ensure BIGINT matches the parent table exactly)
ALTER TABLE `doctor_details`
MODIFY COLUMN `ddet_qualification` VARCHAR(255) NULL DEFAULT NULL,
MODIFY COLUMN `ddet_medical_certificate_url` VARCHAR(255) NULL DEFAULT NULL,
MODIFY COLUMN `ddet_digital_signature_url` VARCHAR(255) NULL DEFAULT NULL,
MODIFY COLUMN `created_by` BIGINT NULL DEFAULT NULL,
MODIFY COLUMN `updated_by` BIGINT NULL DEFAULT NULL;

-- 3. Re-add constraints
ALTER TABLE `doctor_details`
ADD CONSTRAINT `doctor_details_facility_staff_createdby`
  FOREIGN KEY (`created_by`)
  REFERENCES `wmn_dev`.`facility_staff` (`facility_staff_id`)
  ON DELETE SET NULL ON UPDATE CASCADE,
ADD CONSTRAINT `doctor_details_facility_staff_updatedby`
  FOREIGN KEY (`updated_by`)
  REFERENCES `wmn_dev`.`facility_staff` (`facility_staff_id`)
  ON DELETE SET NULL ON UPDATE CASCADE;


-- Remove TAC columns from facility_staff table since we have consent tracking now
ALTER TABLE `facility_staff`
DROP COLUMN `tac_accepted_at`,
DROP COLUMN `tac_accepted`;

-- Add skipped verification timestamp columns to facility_staff and patient tables
ALTER TABLE `facility_staff`
ADD COLUMN `fstf_email_verification_skipped_at` DATETIME NULL AFTER `fstf_email_verified_at`,
ADD COLUMN `fstf_mobile_verification_skipped_at` DATETIME NULL AFTER `fstf_mobile_verified_at`;

--
ALTER TABLE `patient`
ADD COLUMN `pati_email_verification_skipped_at` DATETIME NULL AFTER `pati_email_verified_at`,
ADD COLUMN `pati_phone_verification_skipped_at` DATETIME NULL AFTER `pati_is_phone_verified`;

ALTER TABLE doctor_details
ADD COLUMN ddet_doctor_profile_setup_skipped_at DATETIME NULL;

