ALTER TABLE `appointment`
ADD COLUMN `apts_expired_at` DATETIME NULL AFTER `apts_completed_by_id`,
ADD COLUMN `apts_is_expired` TINYINT NULL AFTER `apts_expired_at`;