ALTER TABLE `appointment_visit`
CHANGE COLUMN `created_at` `created_at` DATETIME NOT NULL ;


ALTER TABLE `appointment_visit`
ADD COLUMN `created_by` BIGINT NOT NULL AFTER `created_at`,
CHANGE COLUMN `visit_id` `visit_id` BIGINT NOT NULL ;