ALTER TABLE `pregnancy_episode` 
CHANGE COLUMN `prge_conception_mode` `prge_conception_mode` VARCHAR(80) NULL DEFAULT NULL ;

ALTER TABLE `visit_gynaecology` 
ADD COLUMN `gyne_cervical_screening_comment` VARCHAR(500) NULL AFTER `gyne_cervical_screening_result`,
ADD COLUMN `gyne_menstural_comments` VARCHAR(500) NULL AFTER `gyne_menopause_attained_year`;

ALTER TABLE `prescription_details` 
ADD COLUMN `pres_route_of_administration` VARCHAR(100) NULL AFTER `pres_meal_timing`;

ALTER TABLE `visit_gynaecology` 
CHANGE COLUMN `gyne_cervical_screening_date` `gyne_cervical_screening_date` YEAR NULL DEFAULT NULL ;


ALTER TABLE `visit_gynaecology` 
ADD COLUMN `gyne_coital_history` VARCHAR(500) NULL AFTER `gyne_weight_change_comments`;



ALTER TABLE `visit_gynaecology` 
CHANGE COLUMN `gyne_bleeding_duration` `gyne_bleeding_duration` VARCHAR(100) NULL DEFAULT NULL ;
