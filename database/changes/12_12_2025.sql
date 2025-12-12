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

