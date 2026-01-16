-- Added action_id for tracking
-- Added otp_delivery_status and otp_delivery_fail_reason for better monitoring of OTP delivery
-- Changed code_hash to code for testing purposes
-- Made ip_address and user_agent length mandatory for improved logging
ALTER TABLE `verification`
ADD COLUMN `action_id` VARCHAR(32) NOT NULL AFTER `patient_id`,
ADD COLUMN `otp_delivery_status` VARCHAR(45) NOT NULL AFTER `attempts`,
ADD COLUMN `otp_delivery_fail_reason` TEXT NULL AFTER `otp_delivery_status`,
CHANGE COLUMN `code_hash` `code` VARCHAR(10) NOT NULL ,
CHANGE COLUMN `ip_address` `ip_address` VARCHAR(45) NOT NULL ,
CHANGE COLUMN `user_agent` `user_agent` VARCHAR(500) NOT NULL;

DROP TABLE IF EXISTS verification;
DROP TABLE IF EXISTS verification_otp;


-- CREATE verification table
CREATE TABLE verification (
  verification_id bigint NOT NULL AUTO_INCREMENT,
  action_id varchar(32) NOT NULL,
  facility_id bigint NOT NULL,
  staff_id bigint DEFAULT NULL,
  patient_id bigint DEFAULT NULL,
  intent varchar(50) NOT NULL,
  email varchar(60) DEFAULT NULL,
  status ENUM('pending', 'verified', 'expired') NOT NULL,
  expires_at datetime NOT NULL,
  verified_at datetime DEFAULT NULL,
  ip_address varchar(45) NOT NULL,
  user_agent varchar(500) NOT NULL,
  created_at datetime NOT NULL,
  updated_at datetime NOT NULL,
  PRIMARY KEY (verification_id)
);

CREATE TABLE verification_otp (
  verification_otp_id bigint NOT NULL AUTO_INCREMENT,
  verification_id bigint NOT NULL,
  otp varchar(10) NOT NULL,
  otp_expires_at datetime NOT NULL,
  status ENUM('sent', 'verified', 'expired', 'failed') NOT NULL,
  attempts int NOT NULL,
  delivery_status varchar(45) NOT NULL,
  delivery_fail_reason text,
  verified_at datetime DEFAULT NULL,
  created_at datetime NOT NULL,
  PRIMARY KEY (verification_otp_id)
);

-- verification table indexes
CREATE UNIQUE INDEX uk_verification_action_id ON verification (action_id);
CREATE INDEX idx_verification_status_expires ON verification (status, expires_at);
CREATE INDEX idx_verification_facility_staff ON verification (facility_id, staff_id);
CREATE INDEX idx_verification_facility_patient ON verification (facility_id, patient_id);
CREATE INDEX idx_verification_email_created ON verification (email, created_at);

-- verification_otp table indexes
CREATE INDEX idx_verification_otp_verification_status ON verification_otp (verification_id, status, otp_expires_at, created_at);
CREATE INDEX idx_verification_otp_code_status ON verification_otp (otp, status);

-- Foreign key constraint
ALTER TABLE verification_otp
ADD CONSTRAINT fk_verification_otp_verification
FOREIGN KEY (verification_id)
REFERENCES verification (verification_id)
ON DELETE CASCADE;

ALTER TABLE `verification`
CHANGE COLUMN `status` `status` ENUM('PENDING', 'VERIFIED', 'EXPIRED') NOT NULL ;

ALTER TABLE `verification_otp`
CHANGE COLUMN `status` `status` ENUM('SENT', 'VERIFIED', 'EXPIRED', 'FAILED') NOT NULL ;

--------------------------------- ADDED PHONE VERIFICATION COLUMNS ---------------------------------

ALTER TABLE verification ADD COLUMN phone VARCHAR(20) NULL;
ALTER TABLE verification ADD COLUMN phone_otp_channel VARCHAR(20) NULL;


--- CREATED USER TOKEN TABLE ---
CREATE TABLE user_token (
    user_token_id BIGINT NOT NULL AUTO_INCREMENT,
    staff_id BIGINT,
    patient_id BIGINT,
    facility_id BIGINT,
    utkn_user_type ENUM('STAFF', 'PATIENT'),
    utkn_token VARCHAR(255),
    utkn_expires_at DATETIME,
    utkn_is_active BOOLEAN,
    utkn_should_expire_after_use BOOLEAN,
    created_at DATETIME,
    PRIMARY KEY (user_token_id)
);