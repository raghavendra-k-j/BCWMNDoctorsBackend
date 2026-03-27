DROP TABLE IF EXISTS `otp_code`;
DROP TABLE IF EXISTS `account_setup`;
DROP TABLE IF EXISTS `otp_session`;

CREATE TABLE `otp_session` (
  `otp_session_id` VARCHAR(32) NOT NULL,
  `otsn_email` VARCHAR(60),
  `otsn_phone` VARCHAR(15),
  `otsn_delivery_channel` VARCHAR(10) NOT NULL,
  `otsn_status` VARCHAR(10) NOT NULL,
  `otsn_current_otp_code_id` VARCHAR(32),
  `otsn_expires_at` DATETIME NOT NULL,
  `otsn_verified_at` DATETIME,
  `otsn_ip_address` VARCHAR(45),
  `otsn_user_agent` VARCHAR(500),
  `otsn_retry_count` INTEGER NOT NULL,
  `otsn_created_at` DATETIME NOT NULL,
  `otsn_updated_at` DATETIME NOT NULL,
  PRIMARY KEY (`otp_session_id`),
  INDEX `idx_otsn_email_status` (`otsn_email`, `otsn_status`),
  INDEX `idx_otsn_phone_status` (`otsn_phone`, `otsn_status`),
  INDEX `idx_otsn_expires_at` (`otsn_expires_at`)
);

CREATE TABLE `otp_code` (
  `otp_code_id` VARCHAR(32) NOT NULL,
  `otp_session_id` VARCHAR(32) NOT NULL,
  `otcd_code` VARCHAR(6) NOT NULL,
  `otcd_status` VARCHAR(10) NOT NULL,
  `otcd_expires_at` DATETIME NOT NULL,
  `otcd_expiry_minutes` INTEGER NOT NULL,
  `otcd_verified_at` DATETIME,
  `otcd_created_at` DATETIME NOT NULL,
  `otcd_updated_at` DATETIME NOT NULL,
  PRIMARY KEY (`otp_code_id`),
  INDEX `idx_otp_session_id` (`otp_session_id`),
  INDEX `idx_otcd_expires_at` (`otcd_expires_at`),
  CONSTRAINT `fk_otcd_otp_session` FOREIGN KEY (`otp_session_id`)
    REFERENCES `otp_session`(`otp_session_id`) ON DELETE CASCADE
);

CREATE TABLE `account_setup` (
  `account_setup_id` VARCHAR(32) NOT NULL,
  `facility_id` BIGINT NOT NULL,
  `acst_user_type` VARCHAR(10) NOT NULL,
  `user_id` VARCHAR(20) NOT NULL,
  `acst_email` VARCHAR(60),
  `acst_phone` VARCHAR(15),
  `acst_primary_verification_mode` VARCHAR(10) NOT NULL,
  `acst_email_verified_at` DATETIME,
  `acst_email_verification_skipped_at` DATETIME,
  `current_email_verification_session_id` VARCHAR(32),
  `acst_phone_verified_at` DATETIME,
  `acst_phone_verification_skipped_at` DATETIME,
  `current_phone_verification_session_id` VARCHAR(32),
  `acst_password_setup_completed_at` DATETIME,
  `acst_doctor_profile_setup_completed_at` DATETIME,
  `acst_expires_at` DATETIME NOT NULL,
  `acst_ip_address` VARCHAR(45) NOT NULL,
  `acst_user_agent` VARCHAR(500) NOT NULL,
  `acst_is_active` BOOLEAN NOT NULL,
  `acst_temp_password_hash` VARCHAR(255),
  `acst_temp_doctor_profile_data` JSON,
  `created_at` DATETIME NOT NULL,
  `updated_at` DATETIME NOT NULL,
  PRIMARY KEY (`account_setup_id`),
  INDEX `idx_facility_id` (`facility_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_acst_user_type` (`acst_user_type`),
  INDEX `idx_acst_expires_at` (`acst_expires_at`),
  INDEX `idx_acst_is_active` (`acst_is_active`),
  INDEX `idx_acst_email` (`acst_email`),
  INDEX `idx_acst_phone` (`acst_phone`)
);