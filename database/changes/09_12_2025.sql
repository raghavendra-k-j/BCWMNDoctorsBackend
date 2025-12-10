SET foreign_key_checks=0;
ALTER TABLE `wmn_dev`.`facility_branch`
CHANGE COLUMN `branch_id` `branch_id` INT NOT NULL AUTO_INCREMENT;
SET foreign_key_checks=1;


ALTER TABLE `wmn_dev`.`facility_staff`
CHANGE COLUMN `fstf_gender` `fstf_gender` ENUM('MALE', 'FEMALE') NULL DEFAULT NULL;


CREATE TABLE `webpage` (
    `webpage_id` BIGINT NOT NULL AUTO_INCREMENT,
    `facility_id` INT NOT NULL,
    `webpage_slug` VARCHAR(255) NOT NULL,
    `title` VARCHAR(255) NOT NULL,
    `subtitle` VARCHAR(255),
    `content` LONGTEXT NOT NULL,
    `created_at` DATETIME,
    `created_by` BIGINT,
    `updated_at` DATETIME,
    `updated_by` BIGINT,
    PRIMARY KEY (`webpage_id`),
    INDEX `idx_facility_id` (`facility_id`),
    INDEX `idx_webpage_slug` (`webpage_slug`),
    CONSTRAINT `fk_webpage_facility`
        FOREIGN KEY (`facility_id`)
        REFERENCES `facility`(`facility_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;





-- Set AUTO_INCREMENT starting value for facility table
ALTER TABLE `facility` AUTO_INCREMENT = 1001;

-- Set AUTO_INCREMENT starting value for branch table
ALTER TABLE `facility_branch` AUTO_INCREMENT = 2001;


ALTER TABLE `wmn_dev`.`facility_staff`
CHANGE COLUMN `fstf_email` `fstf_email` VARCHAR(60) NULL DEFAULT NULL ;













CREATE TABLE clinical_category_master (
    clinical_category_id BIGINT NOT NULL AUTO_INCREMENT,
    cctm_type VARCHAR(50),
    cctm_name VARCHAR(50),
    PRIMARY KEY (clinical_category_id)
);

INSERT INTO clinical_category_master (cctm_type, cctm_name) VALUES
('gynae',      'Gynae'),
('antenatal',  'Antenatal'),
('post-natal', 'Post-natal'),
('general',    'General');


INSERT INTO appointment_type_master
(
    appointment_type_master_id,
    aptm_apt_type_name,
    aptm_description,
    is_active,
    activated_at,
    created_by,
    created_at,
    updated_at
)
VALUES
(
    802,
    'First-time',
    'Initial consultation for new issues',
    1,
    NOW(),
    1,
    NOW(),
    NOW()
),
(
    803,
    'Follow-up',
    'Routine follow-up on existing treatment',
    1,
    NOW(),
    1,
    NOW(),
    NOW()
),
(
    804,
    'Reports review',
    'Consultation to review lab or scan results',
    1,
    NOW(),
    1,
    NOW(),
    NOW()
);



ALTER TABLE appointment
    -- Maps to: private ConsultationMode consultationMode;
    -- Note: Assuming the Converter maps to a String. If it maps to Integer, change VARCHAR(50) to INT.
    ADD COLUMN apts_consultation_mode VARCHAR(50) DEFAULT NULL AFTER apts_status,

    -- Maps to: private Long clinicalCategoryId;
    ADD COLUMN apts_clinical_category_id BIGINT DEFAULT NULL AFTER apts_consultation_mode;