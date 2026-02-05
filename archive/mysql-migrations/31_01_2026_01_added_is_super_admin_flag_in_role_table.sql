ALTER TABLE `staff_role`
ADD COLUMN `is_super_admin` TINYINT NULL AFTER `srol_is_default`;

-- Disable safe updates temporarily to allow bulk updates
SET SQL_SAFE_UPDATES = 0;
UPDATE `staff_role` SET `is_super_admin` = 0 WHERE `is_super_admin` IS NULL;
-- Re-enable safe updates
SET SQL_SAFE_UPDATES = 1;
ALTER TABLE `staff_role`
MODIFY COLUMN `is_super_admin` TINYINT NOT NULL;


-- srol_is_default
SET SQL_SAFE_UPDATES = 0;
UPDATE `staff_role` SET `srol_is_default` = 0 WHERE `srol_is_default` IS NULL;
SET SQL_SAFE_UPDATES = 1;
ALTER TABLE `staff_role`
MODIFY COLUMN `srol_is_default` TINYINT NOT NULL;


ALTER TABLE `staff_role`
CHANGE COLUMN `is_super_admin` `srol_is_super_admin` TINYINT NOT NULL ;


