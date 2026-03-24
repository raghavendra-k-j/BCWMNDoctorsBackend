-- Account Setup Table
-- Manages the onboarding flow for new staff and patient accounts

CREATE TABLE `account_setup` (
  -- Primary Key
  `acst_account_setup_id` VARCHAR(32) NOT NULL COMMENT 'Unique account setup identifier (UUID)',
  `acst_facility_id` BIGINT NOT NULL COMMENT 'Facility ID for quick lookup',

  -- User Information
  `acst_user_type` VARCHAR(10) NOT NULL COMMENT 'STAFF or PATIENT',
  `acst_user_id` VARCHAR(20) NOT NULL COMMENT 'Reference to user being onboarded',

  -- Contact Information
  `acst_email` VARCHAR(60) COMMENT 'Email address for verification',
  `acst_phone` VARCHAR(15) COMMENT 'Phone number for verification',

  -- Verification Configuration
  `acst_primary_verification_mode` VARCHAR(10) NOT NULL COMMENT 'EMAIL or PHONE - primary verification method',

  -- Email Verification Tracking
  `acst_email_verified_at` DATETIME COMMENT 'When email was verified',
  `acst_email_verification_skipped_at` DATETIME COMMENT 'When email verification was skipped',
  `acst_current_email_verification_session_id` VARCHAR(32) COMMENT 'Reference to current email OTP session',

  -- Phone Verification Tracking
  `acst_phone_verified_at` DATETIME COMMENT 'When phone was verified',
  `acst_phone_verification_skipped_at` DATETIME COMMENT 'When phone verification was skipped',
  `acst_current_phone_verification_session_id` VARCHAR(32) COMMENT 'Reference to current phone OTP session',

  -- Setup Completion Tracking
  `acst_password_setup_completed_at` DATETIME COMMENT 'When password setup was completed',
  `acst_doctor_profile_setup_completed_at` DATETIME COMMENT 'When doctor profile setup was completed (staff only)',

  -- Session Expiry
  `acst_expires_at` DATETIME NOT NULL COMMENT 'Session expiration',

  -- Request Metadata
  `acst_ip_address` VARCHAR(45) NOT NULL COMMENT 'Client IP address',
  `acst_user_agent` VARCHAR(500) NOT NULL COMMENT 'Client user agent string',

  -- Status
  `acst_is_active` BOOLEAN NOT NULL COMMENT 'Whether the setup session is active',

  -- Audit Timestamps
  `created_at` DATETIME NOT NULL COMMENT 'Record creation timestamp',

  PRIMARY KEY (`acst_account_setup_id`),
  INDEX `idx_acst_facility_id` (`acst_facility_id`),
  INDEX `idx_acst_user_id` (`acst_user_id`),
  INDEX `idx_acst_user_type` (`acst_user_type`),
  INDEX `idx_acst_expires_at` (`acst_expires_at`),
  INDEX `idx_acst_is_active` (`acst_is_active`),
  INDEX `idx_acst_email` (`acst_email`),
  INDEX `idx_acst_phone` (`acst_phone`)
);

-- Temporary Storage Columns (for account setup in progress)
-- These store data temporarily until account setup is fully completed

-- Temporary password hash (cleared after account setup completion)
ALTER TABLE `account_setup`
ADD COLUMN `acst_temp_password_hash` VARCHAR(255) COMMENT 'Temporary password hash (cleared after completion)';

-- Temporary doctor profile data stored as JSON (cleared after account setup completion)
ALTER TABLE `account_setup`
ADD COLUMN `acst_temp_doctor_profile_data` JSON COMMENT 'Temporary doctor profile data as JSON (cleared after completion)';

