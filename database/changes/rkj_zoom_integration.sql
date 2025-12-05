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

