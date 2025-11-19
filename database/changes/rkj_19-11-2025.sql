ALTER TABLE `aryamba_clinical_mgmt`.`staff_role`
DROP COLUMN `updated_by_username`,
DROP COLUMN `created_by_username`,
CHANGE COLUMN `created_by_id` `created_by` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `updated_by_id` `updated_by` BIGINT NULL DEFAULT NULL ;
