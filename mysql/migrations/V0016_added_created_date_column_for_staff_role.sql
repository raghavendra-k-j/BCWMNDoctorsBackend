ALTER TABLE `visit_gynaecology` 
CHANGE COLUMN `gyne_cycle_length` `gyne_cycle_length` VARCHAR(100) NULL DEFAULT NULL ;


ALTER TABLE conditions
MODIFY created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE conditions
MODIFY updated_at TIMESTAMP 
DEFAULT CURRENT_TIMESTAMP 
ON UPDATE CURRENT_TIMESTAMP;


DROP TABLE `medical_history`;
DROP TABLE `medical_history_data`;

ALTER TABLE `staff_role_permission` 
ADD COLUMN `created_by` BIGINT NULL AFTER `created_at`,
ADD COLUMN `updated_at` DATETIME(6) NULL AFTER `created_by`,
ADD COLUMN `updated_by` BIGINT NULL AFTER `updated_at`;


ALTER TABLE staff_role_permission
MODIFY created_at DATETIME;

ALTER TABLE staff_role_permission
MODIFY updated_at DATETIME;


ALTER TABLE staff_role
MODIFY created_at DATETIME;

ALTER TABLE staff_role
MODIFY updated_at DATETIME;


ALTER TABLE `conditions` 
COMMENT = 'Master Table to store Diagnosis, Complications.' , RENAME TO  `clinical_conditions_master` ;
