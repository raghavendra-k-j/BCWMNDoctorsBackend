-- OTP Session Module Tables
-- Handles OTP session and code management for multi-factor authentication

-- OTP Session Table
CREATE TABLE `otp_session` (
  -- Primary Key
  `otp_session_id` VARCHAR(32) NOT NULL COMMENT 'Unique session identifier (UUID)',

  -- Contact Information (one will be populated based on delivery channel)
  `otsn_email` VARCHAR(60) COMMENT 'Email address for email-based OTP',
  `otsn_phone` VARCHAR(15) COMMENT 'Phone number for SMS/WhatsApp OTP',

  -- Delivery Configuration
  `otsn_delivery_channel` VARCHAR(10) NOT NULL COMMENT 'EMAIL, SMS, or WHATSAPP',
  `otsn_status` VARCHAR(10) NOT NULL COMMENT 'PENDING, VERIFIED, EXPIRED',

  -- Current OTP Reference
  `otsn_current_otp_code_id` VARCHAR(32) COMMENT 'Reference to current active OTP code',

  -- Session Expiry
  `otsn_expires_at` DATETIME NOT NULL COMMENT 'Session expiration',
  `otsn_verified_at` DATETIME COMMENT 'When the OTP was successfully verified',

  -- Request Metadata
  `otsn_ip_address` VARCHAR(45) COMMENT 'Client IP address',
  `otsn_user_agent` VARCHAR(500) COMMENT 'Client user agent string',

  -- Audit Timestamps
  `otsn_created_at` DATETIME NOT NULL COMMENT 'Record creation timestamp',
  `otsn_updated_at` DATETIME NOT NULL COMMENT 'Record last update timestamp',

  PRIMARY KEY (`otp_session_id`),
  INDEX `idx_otsn_email_status` (`otsn_email`, `otsn_status`),
  INDEX `idx_otsn_phone_status` (`otsn_phone`, `otsn_status`),
  INDEX `idx_otsn_expires_at` (`otsn_expires_at`)
);

-- OTP Code Table
CREATE TABLE `otp_code` (
  -- Primary Key
  `otp_code_id` VARCHAR(32) NOT NULL COMMENT 'Unique OTP code identifier (UUID)',

  -- Session Reference
  `otcd_otp_session_id` VARCHAR(32) NOT NULL COMMENT 'Reference to parent OTP session',

  -- OTP Details
  `otcd_code` VARCHAR(6) NOT NULL COMMENT '6-digit OTP code',
  `otcd_status` VARCHAR(10) NOT NULL COMMENT 'SENT or VERIFIED',

  -- Code Expiry
  `otcd_expires_at` DATETIME NOT NULL COMMENT 'OTP expiration',
  `otcd_verified_at` DATETIME COMMENT 'When this OTP was verified',

  -- Audit Timestamps
  `otcd_created_at` DATETIME NOT NULL COMMENT 'Record creation timestamp',
  `otcd_updated_at` DATETIME NOT NULL COMMENT 'Record last update timestamp',

  PRIMARY KEY (`otp_code_id`),
  INDEX `idx_otcd_session_id` (`otcd_otp_session_id`),
  INDEX `idx_otcd_expires_at` (`otcd_expires_at`),
  CONSTRAINT `fk_otcd_otp_session` FOREIGN KEY (`otcd_otp_session_id`)
    REFERENCES `otp_session`(`otp_session_id`) ON DELETE CASCADE
);