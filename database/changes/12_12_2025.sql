CREATE TABLE login_session (
    session_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_type VARCHAR(20) NOT NULL,
    staff_id BIGINT,
    patient_id BIGINT,
    identifier VARCHAR(60),
    email VARCHAR(255),
    username VARCHAR(255),
    phone VARCHAR(20),
    secret_key VARCHAR(32) NOT NULL,
    login_at DATETIME NOT NULL,
    expires_at DATETIME NOT NULL,
    logout_at DATETIME,
    ip_address VARCHAR(45),
    user_agent VARCHAR(255),
    is_active BOOLEAN DEFAULT TRUE NOT NULL,
    INDEX idx_staff_id (staff_id),
    INDEX idx_patient_id (patient_id),
    INDEX idx_user_type (user_type),
    INDEX idx_is_active (is_active),
    INDEX idx_expires_at (expires_at),
    CONSTRAINT chk_user_reference CHECK (
        (user_type = 'STAFF' AND staff_id IS NOT NULL AND patient_id IS NULL) OR
        (user_type = 'PATIENT' AND patient_id IS NOT NULL AND staff_id IS NULL)
    )
);


DROP TABLE `staff_login_session`;


ALTER TABLE `login_session`
DROP COLUMN `phone`,
DROP COLUMN `username`,
DROP COLUMN `email`;


ALTER TABLE `patient`
CHANGE COLUMN `facility_id` `facility_id` BIGINT NULL AFTER `patient_id`;


CREATE TABLE config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    facility_id BIGINT NOT NULL,
    config_key VARCHAR(60) NOT NULL,
    config_value LONGTEXT,
    data_type VARCHAR(50),
    config_group VARCHAR(100),
    updated_at DATETIME,
    CONSTRAINT uk_config_facility_key UNIQUE (facility_id, config_key),
    INDEX idx_facility_id (facility_id),
    INDEX idx_config_key (config_key),
    INDEX idx_config_group (config_group)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- Added logout reason column to login_session table
ALTER TABLE `login_session`
ADD COLUMN `logout_reason` VARCHAR(50) NULL AFTER `is_active`;


-- Removed the foreign key constraints on created_by and updated_by columns in patient_uploaded_report table
-- to change their data types to BIGINT to fix the issue with doctor id
ALTER TABLE `patient_uploaded_report`
DROP FOREIGN KEY `patient_uploaded_report_facility_staff_createdby`,
DROP FOREIGN KEY `patient_uploaded_report_facility_staff_updatedby`;

ALTER TABLE `patient_uploaded_report`
CHANGE COLUMN `created_by` `created_by` BIGINT NULL DEFAULT NULL,
CHANGE COLUMN `updated_by` `updated_by` BIGINT NULL DEFAULT NULL;






