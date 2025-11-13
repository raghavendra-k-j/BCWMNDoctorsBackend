-- =========================================================
-- facility
-- =========================================================
CREATE TABLE `facility` (
  `id`                   BIGINT       NOT NULL AUTO_INCREMENT,
  `code`                 VARCHAR(32),
  `name`                 VARCHAR(150) NOT NULL,
  `type`                 VARCHAR(50)  NOT NULL,
  `logo_url`             VARCHAR(255),
  `address_line1`        VARCHAR(200) NOT NULL,
  `address_landmark`     VARCHAR(200),
  `city`                 VARCHAR(100) NOT NULL,
  `state`                VARCHAR(100) NOT NULL,
  `pincode`              VARCHAR(6)   NOT NULL,
  `country`              VARCHAR(50)  NOT NULL,
  `contact_number`       VARCHAR(15),
  `website`              VARCHAR(120),
  `email`                VARCHAR(60),

  `is_active`            TINYINT(1),
  `activated_at`         DATETIME(6),
  `inactivated_at`       DATETIME(6),
  `inactivated_reason`   VARCHAR(150),

  `created_by_id`        BIGINT,
  `created_by_username`  VARCHAR(120),
  `created_at`           DATETIME(6),
  `updated_by_id`        BIGINT,
  `updated_by_username`  VARCHAR(120),
  `updated_at`           DATETIME(6),

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_facility_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================
-- facility_branch
-- =========================================================
CREATE TABLE `facility_branch` (
  `id`                   BIGINT NOT NULL AUTO_INCREMENT,
  `facility_id`          BIGINT NOT NULL,

  `code`                 VARCHAR(32),
  `name`                 VARCHAR(100) NOT NULL,
  `type`                 VARCHAR(50)  NOT NULL,
  `logo_url`             VARCHAR(255),

  `address_line1`        VARCHAR(200) NOT NULL,
  `address_landmark`     VARCHAR(200),
  `city`                 VARCHAR(100) NOT NULL,
  `state`                VARCHAR(100) NOT NULL,
  `pincode`              VARCHAR(6)   NOT NULL,
  `country`              VARCHAR(50)  NOT NULL,

  `contact_number`       VARCHAR(15),
  `website`              VARCHAR(120),
  `email`                VARCHAR(60),

  `is_active`            TINYINT(1),
  `activated_at`         DATETIME(6),
  `inactivated_at`       DATETIME(6),
  `inactivated_reason`   VARCHAR(150),

  `created_by_id`        BIGINT,
  `created_by_username`  VARCHAR(120),
  `created_at`           DATETIME(6),
  `updated_by_id`        BIGINT,
  `updated_by_username`  VARCHAR(120),
  `updated_at`           DATETIME(6),

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_facility_branch_facility_code` (`facility_id`, `code`),
  KEY `idx_facility_branch_facility_id` (`facility_id`),
  CONSTRAINT `fk_facility_branch_facility`
    FOREIGN KEY (`facility_id`) REFERENCES `facility` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================
-- staff_role
-- =========================================================
CREATE TABLE `staff_role` (
  `id`                  BIGINT NOT NULL AUTO_INCREMENT,
  `facility_id`         BIGINT NOT NULL,
  `branch_id`           BIGINT NOT NULL,
  `type`                VARCHAR(50)  NOT NULL,
  `is_default`          TINYINT(1),
  `name`                VARCHAR(150) NOT NULL,
  `description`         TEXT,

  `is_active`           TINYINT(1),
  `activated_at`        DATETIME(6),
  `inactivated_at`      DATETIME(6),
  `inactivated_reason`  VARCHAR(150),

  `created_by_id`       BIGINT,
  `created_by_username` VARCHAR(120),
  `created_at`          DATETIME(6),
  `updated_by_id`       BIGINT,
  `updated_by_username` VARCHAR(120),
  `updated_at`          DATETIME(6),

  PRIMARY KEY (`id`),
  KEY `idx_staff_role_facility_id` (`facility_id`),
  KEY `idx_staff_role_branch_id`   (`branch_id`),

  CONSTRAINT `fk_staff_role_facility`
    FOREIGN KEY (`facility_id`) REFERENCES `facility` (`id`),
  CONSTRAINT `fk_staff_role_branch`
    FOREIGN KEY (`branch_id`)   REFERENCES `facility_branch` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================
-- facility_staff
-- =========================================================
CREATE TABLE `facility_staff` (
  `id`                    BIGINT NOT NULL AUTO_INCREMENT,
  `facility_id`           BIGINT NOT NULL,
  `branch_id`             BIGINT NOT NULL,
  `role_id`               BIGINT NOT NULL,

  `code`                  VARCHAR(32),
  `uid`                   VARCHAR(32)  NOT NULL,
  `username`              VARCHAR(150) NOT NULL,
  `first_name`            VARCHAR(100) NOT NULL,
  `last_name`             VARCHAR(100),
  `email`                 VARCHAR(60)  NOT NULL,
  `phone`                 VARCHAR(15),
  `gender`                ENUM('Male','Female','Other') NOT NULL,
  `password_hash`         VARCHAR(255) NOT NULL,

  `profile_picture_url`   VARCHAR(255),
  `show_profile_picture`  TINYINT(1),

  `user_tac_accept`       TINYINT(1),

  `is_active`             TINYINT(1),
  `activated_at`          DATETIME(6),
  `inactivated_at`        DATETIME(6),
  `inactivated_reason`    VARCHAR(150),

  `created_by_id`         BIGINT,
  `created_by_username`   VARCHAR(120),
  `created_at`            DATETIME(6),
  `updated_by_id`         BIGINT,
  `updated_by_username`   VARCHAR(120),
  `updated_at`            DATETIME(6),

  PRIMARY KEY (`id`),

  UNIQUE KEY `uk_facility_staff_fac_code`             (`facility_id`, `code`),
  UNIQUE KEY `uk_facility_staff_uid`                  (`uid`),
  UNIQUE KEY `uk_facility_staff_fac_branch_username`  (`facility_id`, `branch_id`, `username`),
  UNIQUE KEY `uk_facility_staff_fac_branch_email`     (`facility_id`, `branch_id`, `email`),

  KEY `idx_facility_staff_facility_id` (`facility_id`),
  KEY `idx_facility_staff_branch_id`   (`branch_id`),
  KEY `idx_facility_staff_role_id`     (`role_id`),

  CONSTRAINT `fk_facility_staff_facility`
    FOREIGN KEY (`facility_id`) REFERENCES `facility` (`id`),
  CONSTRAINT `fk_facility_staff_branch`
    FOREIGN KEY (`branch_id`)  REFERENCES `facility_branch` (`id`),
  CONSTRAINT `fk_facility_staff_role`
    FOREIGN KEY (`role_id`)    REFERENCES `staff_role` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================
-- facility_doctor
-- =========================================================
CREATE TABLE `facility_doctor` (
  `id`                        BIGINT NOT NULL AUTO_INCREMENT,
  `facility_id`               BIGINT NOT NULL,
  `branch_id`                 BIGINT NOT NULL,

  `staff_id`                  BIGINT NOT NULL,

  `speciality`                VARCHAR(150) NOT NULL,
  `qualification`             VARCHAR(150),
  `registration_no`           VARCHAR(100) NOT NULL,
  `registration_certificate_url` VARCHAR(255),
  `career_start_date`         DATE,
  `join_date`                 DATE,
  `years_of_experience`       INT,
  `digital_signature_url`     VARCHAR(255),

  `created_by_id`             BIGINT,
  `created_by_username`       VARCHAR(120),
  `created_at`                DATETIME(6),
  `updated_by_id`             BIGINT,
  `updated_by_username`       VARCHAR(120),
  `updated_at`                DATETIME(6),

  PRIMARY KEY (`id`),

  KEY `idx_facility_doctor_facility_id` (`facility_id`),
  KEY `idx_facility_doctor_branch_id`   (`branch_id`),
  KEY `idx_facility_doctor_staff_id`    (`staff_id`),

  CONSTRAINT `fk_facility_doctor_facility`
    FOREIGN KEY (`facility_id`) REFERENCES `facility` (`id`),
  CONSTRAINT `fk_facility_doctor_branch`
    FOREIGN KEY (`branch_id`)   REFERENCES `facility_branch` (`id`),
  CONSTRAINT `fk_facility_doctor_staff`
    FOREIGN KEY (`staff_id`)    REFERENCES `facility_staff` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- =========================================================
-- staff_login_session
-- =========================================================
CREATE TABLE `staff_login_session` (
  `id`                   BIGINT       NOT NULL AUTO_INCREMENT,
  `facility_id`          BIGINT       NOT NULL,
  `branch_id`            BIGINT       NOT NULL,
  `staff_id`             BIGINT       NOT NULL,

  `identifier_used`      VARCHAR(150),
  `email`                VARCHAR(60),
  `username`             VARCHAR(150),
  `phone`                VARCHAR(15),

  `session_id`           VARCHAR(32)  NOT NULL,
  `login_at`             DATETIME(6)  NOT NULL,
  `expires_at`           DATETIME(6),
  `logout_at`            DATETIME(6),

  `ip_address`           VARCHAR(45),
  `user_agent`           VARCHAR(255),

  `is_active`            TINYINT(1),

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_staff_login_session_id` (`session_id`),

  KEY `idx_staff_login_session_staff_id`    (`staff_id`),
  KEY `idx_staff_login_session_facility_id` (`facility_id`),
  KEY `idx_staff_login_session_branch_id`   (`branch_id`),
  KEY `idx_staff_login_session_active`      (`is_active`),

  CONSTRAINT `fk_staff_login_session_facility`
    FOREIGN KEY (`facility_id`) REFERENCES `facility` (`id`),
  CONSTRAINT `fk_staff_login_session_branch`
    FOREIGN KEY (`branch_id`)   REFERENCES `facility_branch` (`id`),
  CONSTRAINT `fk_staff_login_session_staff`
    FOREIGN KEY (`staff_id`)    REFERENCES `facility_staff` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- =========================================================
-- audit_log
-- =========================================================
CREATE TABLE `audit_log` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT,
  `action`       VARCHAR(50),
  `user_name`    VARCHAR(120),
  `table_name`   VARCHAR(50),
  `column_name`  VARCHAR(50),
  `record_id`    VARCHAR(50),
  `old_value`    TEXT,
  `new_value`    TEXT,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
-- =========================================================

CREATE TABLE `permission_group` (
  `id` varchar(100) NOT NULL,
  `name` varchar(150) NOT NULL,
  `display_order` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_group_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


CREATE TABLE `permission` (
  `id` varchar(100) NOT NULL,
  `name` varchar(150) NOT NULL,
  `description` text,
  `display_order` int DEFAULT NULL,
  `group_id` varchar(100) NOT NULL,
  `implicit_ids` json DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_name` (`name`),
  KEY `idx_permission_group_id` (`group_id`),
  KEY `idx_permission_display_order` (`group_id`,`display_order`),
  CONSTRAINT `fk_permission_group` FOREIGN KEY (`group_id`) REFERENCES `permission_group` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `role_type_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_type` varchar(50) NOT NULL,
  `permission_id` varchar(100) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_type_permission` (`role_type`,`permission_id`),
  KEY `idx_role_type_permission_type` (`role_type`),
  KEY `idx_role_type_permission_permission` (`permission_id`),
  CONSTRAINT `fk_role_type_permission` FOREIGN KEY (`permission_id`) REFERENCES `permission` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


CREATE TABLE `staff_role_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL,
  `permission_id` varchar(100) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_staff_role_permission` (`role_id`,`permission_id`),
  KEY `idx_staff_role_permission_role` (`role_id`),
  KEY `idx_staff_role_permission_permission` (`permission_id`),
  CONSTRAINT `fk_staff_role_permission_permission` FOREIGN KEY (`permission_id`) REFERENCES `permission` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_staff_role_permission_role` FOREIGN KEY (`role_id`) REFERENCES `staff_role` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;



ALTER TABLE `facility`
DROP COLUMN `updated_by_username`,
DROP COLUMN `created_by_username`,
CHANGE COLUMN `id` `facility_id` BIGINT NOT NULL AUTO_INCREMENT ,
CHANGE COLUMN `code` `facility_code` VARCHAR(32) NULL DEFAULT NULL ,
CHANGE COLUMN `created_by_id` `created_by` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `updated_by_id` `updated_by` BIGINT NULL DEFAULT NULL ;


ALTER TABLE `facility_branch`
DROP COLUMN `updated_by_username`,
DROP COLUMN `created_by_username`,
CHANGE COLUMN `id` `branch_id` BIGINT NOT NULL AUTO_INCREMENT ,
CHANGE COLUMN `code` `branch_code` VARCHAR(32) NULL DEFAULT NULL ,
CHANGE COLUMN `contact_number` `phone` VARCHAR(15) NULL DEFAULT NULL ,
CHANGE COLUMN `created_by_id` `created_by` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `updated_by_id` `updated_by` BIGINT NULL DEFAULT NULL ;


DROP TABLE IF EXISTS `staff_login_session`;
CREATE TABLE `staff_login_session` (
  `session_id`      BIGINT       NOT NULL AUTO_INCREMENT,
  `staff_id`        BIGINT       NOT NULL,

  `identifier_used` VARCHAR(150),
  `email`           VARCHAR(60),
  `username`        VARCHAR(150),
  `phone`           VARCHAR(15),

  `secret_key`      VARCHAR(32)  NOT NULL,
  `login_at`        DATETIME(6)  NOT NULL,
  `expires_at`      DATETIME(6),
  `logout_at`       DATETIME(6),

  `ip_address`      VARCHAR(45),
  `user_agent`      VARCHAR(255),

  `is_active`       TINYINT(1),

  PRIMARY KEY (`session_id`),
  UNIQUE KEY `uk_staff_login_session_secret_key` (`secret_key`),
  KEY `idx_staff_login_session_staff_id` (`staff_id`),
  KEY `idx_staff_login_session_active` (`is_active`),

  CONSTRAINT `fk_staff_login_session_staff`
    FOREIGN KEY (`staff_id`) REFERENCES `facility_staff` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;





CREATE TABLE patient (
    -- Primary Key
    patient_id BIGINT AUTO_INCREMENT PRIMARY KEY,

    -- Foreign Keys
    facility_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,

    -- Patient Number
    hospital_no VARCHAR(20),

    -- Basic Info
    name VARCHAR(100) NOT NULL,
    dob DATE NOT NULL,
    age SMALLINT,
    profile_picture_url VARCHAR(255),
    occupation VARCHAR(100),

    -- Contact
    phone VARCHAR(15),
    phone_secondary VARCHAR(15),
    whatsapp_number VARCHAR(15),
    email VARCHAR(60),

    -- Address
    address_line_1 VARCHAR(100),
    address_line_2 VARCHAR(100),
    city VARCHAR(50),
    state VARCHAR(50),
    country VARCHAR(50),
    pincode VARCHAR(10),

    -- Blood Information & Vitals
    blood_group ENUM('A','B','AB','O'),
    blood_rh_factor ENUM('Positive','Negative'),
    height DECIMAL(5,2),
    weight DECIMAL(5,2),

    -- Husband Info
    husband_name VARCHAR(100),
    husband_occupation VARCHAR(100),
    husband_blood_group ENUM('A','B','AB','O'),
    husband_blood_rh_factor ENUM('Positive','Negative'),

    -- Emergency Contact
    emergency_contact_name VARCHAR(100),
    emergency_contact_relationship VARCHAR(50),
    emergency_contact_phone VARCHAR(15),

    -- Health & Clinical Info
    allergies TEXT,
    risk_factors TEXT,
    plan_of_management TEXT,
    comments TEXT,

    -- Authentication
    password_hash VARCHAR(255),
    is_init_password_changed BOOLEAN,

    -- Terms Acceptance
    tac_accepted BOOLEAN,
    tac_accepted_at DATETIME,

    -- Status
    is_active BOOLEAN,
    inactivated_at DATETIME,
    inactivated_reason VARCHAR(255),

    -- Audit
    created_at DATETIME NOT NULL,
    created_by BIGINT,
    updated_at DATETIME NOT NULL,
    updated_by BIGINT,

    -- Constraints
    UNIQUE KEY uk_patient_facility_branch_hospital_no (facility_id, branch_id, hospital_no),
    UNIQUE KEY uk_patient_facility_branch_email (facility_id, branch_id, email),
    KEY idx_patient_facility_id (facility_id),
    KEY idx_patient_branch_id (branch_id),
    CONSTRAINT fk_patient_facility
        FOREIGN KEY (facility_id) REFERENCES facility (facility_id),
    CONSTRAINT fk_patient_branch
        FOREIGN KEY (branch_id) REFERENCES facility_branch (branch_id)
);
