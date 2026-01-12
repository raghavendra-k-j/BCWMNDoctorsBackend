-- Adding audit columns to messaging_template table to track creation and updates
ALTER TABLE messaging_template
ADD COLUMN created_at DATETIME(6) DEFAULT NULL,
ADD COLUMN created_by BIGINT DEFAULT NULL,
ADD COLUMN updated_at DATETIME(6) DEFAULT NULL,
ADD COLUMN updated_by BIGINT DEFAULT NULL;


-- Added meeting participants table required for auditing and loggin of meeting participants
-- and to restrict number of participants in a meeting
CREATE TABLE `meeting_participant` (
  `meeting_participant_id` VARCHAR(32) NOT NULL,
  `meeting_id` BIGINT NOT NULL,
  `staff_id` BIGINT DEFAULT NULL,
  `patient_id` BIGINT DEFAULT NULL,
  `session_token` VARCHAR(255) DEFAULT NULL,
  `joined_at` DATETIME DEFAULT NULL,
  `left_at` DATETIME DEFAULT NULL,
  `last_active_at` DATETIME DEFAULT NULL,
  `created_at` DATETIME DEFAULT NULL,
  `updated_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`meeting_participant_id`),
  KEY `idx_meeting_participant_meeting` (`meeting_id`),
  KEY `idx_meeting_participant_staff` (`staff_id`),
  KEY `idx_meeting_participant_patient` (`patient_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;