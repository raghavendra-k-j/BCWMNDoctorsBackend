CREATE TABLE `appt_meeting` (
  `appt_meeting_id` int NOT NULL AUTO_INCREMENT,
  `appt_id` int NOT NULL,
  `host_link` varchar(255) DEFAULT NULL,
  `participant_link` varchar(255) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`appt_meeting_id`),
  UNIQUE KEY `uk_appt_meeting_appt_id` (`appt_id`),
  KEY `idx_appt_meeting_appt_id` (`appt_id`),
  CONSTRAINT `fk_appt_meeting_appointment` FOREIGN KEY (`appt_id`) REFERENCES `appointment` (`appointment_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

ALTER TABLE `appt_meeting`
  RENAME COLUMN `host_link` TO `doctor_link`,
  RENAME COLUMN `participant_link` TO `patient_link`,
  ADD COLUMN `co_host_link` VARCHAR(255) DEFAULT NULL AFTER `doctor_link`,
  ADD COLUMN `co_participant_link` VARCHAR(255) DEFAULT NULL AFTER `patient_link`;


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


ALTER TABLE `aryamba_clinical_management_dev`.`facility_staff`
CHANGE COLUMN `fstf_email` `fstf_email` VARCHAR(60) NULL DEFAULT NULL ;
