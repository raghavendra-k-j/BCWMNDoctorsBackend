ALTER TABLE `facility_branch`
DROP FOREIGN KEY `fk_facility_branch_facility`;

ALTER TABLE `facility_branch`
CHANGE COLUMN `fbrn_logo` `fbrn_logo` VARCHAR(255) NULL DEFAULT NULL ,
CHANGE COLUMN `fbrn_website` `fbrn_website` VARCHAR(120) NULL DEFAULT NULL ,
CHANGE COLUMN `fbrn_email` `fbrn_email` VARCHAR(60) NULL DEFAULT NULL ,
CHANGE COLUMN `activated_at` `activated_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `inactivated_at` `inactivated_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `created_by` `created_by` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `updated_by` `updated_by` BIGINT NULL DEFAULT NULL ,
DROP INDEX `fk_facility_branch_facility` ;
;

ALTER TABLE `facility_branch`
CHANGE COLUMN `fbrn_type` `fbrn_type` ENUM('CLINIC', 'HOSPITAL') NULL DEFAULT NULL ;


ALTER TABLE doctor_availability DROP FOREIGN KEY fk_doctor_availability_facility_branch;
ALTER TABLE doctor_details DROP FOREIGN KEY doctor_details_facility_branch;
ALTER TABLE doctor_nonworking_days DROP FOREIGN KEY doctor_nonworking_days_facility_branch;
ALTER TABLE facility_holiday DROP FOREIGN KEY fk_facility_holiday_facility_branch;
ALTER TABLE investigation_header DROP FOREIGN KEY fk_investigation_history_facility_branch;
ALTER TABLE notification_channel_master DROP FOREIGN KEY fk_notification_channel_master_facility_branch;
ALTER TABLE patient_uploaded_report DROP FOREIGN KEY fk_patient_uploaded_report_facility_branch;
ALTER TABLE prescription_details DROP FOREIGN KEY fk_prescription_details_facility_branch;
ALTER TABLE staff_role DROP FOREIGN KEY fk_staff_role_facility_branch;
ALTER TABLE visit_header DROP FOREIGN KEY fk_visit_header_facility_branch;
ALTER TABLE visit_history DROP FOREIGN KEY fk_visit_history_facility_branch;

ALTER TABLE `facility_branch`
CHANGE COLUMN `facility_id` `facility_id` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `branch_id` `branch_id` BIGINT NOT NULL AUTO_INCREMENT;

TRUNCATE `facility_branch`;

ALTER TABLE `facility_branch`
CHANGE COLUMN `branch_id` `branch_id` BIGINT NOT NULL AUTO_INCREMENT FIRST,
CHANGE COLUMN `facility_id` `facility_id` BIGINT NOT NULL ,
CHANGE COLUMN `fbrn_type` `fbrn_type` ENUM('CLINIC', 'HOSPITAL') NOT NULL ,
CHANGE COLUMN `fbrn_name` `fbrn_name` VARCHAR(200) NOT NULL ,
CHANGE COLUMN `fbrn_address_line1` `fbrn_address_line1` VARCHAR(200) NOT NULL ,
CHANGE COLUMN `fbrn_city` `fbrn_city` VARCHAR(100) NOT NULL ,
CHANGE COLUMN `fbrn_state` `fbrn_state` VARCHAR(100) NOT NULL ,
CHANGE COLUMN `fbrn_pincode` `fbrn_pincode` VARCHAR(6) NOT NULL ,
CHANGE COLUMN `fbrn_country` `fbrn_country` VARCHAR(50) NOT NULL ,
CHANGE COLUMN `is_active` `is_active` TINYINT(1) NOT NULL ,
CHANGE COLUMN `activated_at` `activated_at` DATETIME NOT NULL ,
CHANGE COLUMN `created_at` `created_at` DATETIME NOT NULL ,
CHANGE COLUMN `updated_at` `updated_at` DATETIME NOT NULL ;

ALTER TABLE `facility_branch`
CHANGE COLUMN `inactivated_reason` `inactivated_reason` VARCHAR(150) NULL DEFAULT NULL ;


-- Remove obsolete role_type_permission entries
SET SQL_SAFE_UPDATES = 0;
DELETE FROM role_type_permission WHERE srtp_role_type = 'super admin';
DELETE FROM role_type_permission WHERE srtp_role_type = 'super_admin';
DELETE FROM role_type_permission WHERE srtp_role_type IN ('front desk', 'front_desk');
SET SQL_SAFE_UPDATES = 1;



-- ==========================================================
-- STEP 1: DROP ALL FOREIGN KEYS LINKED TO FACILITY
-- ==========================================================
ALTER TABLE `doctor_availability` DROP FOREIGN KEY `fk_doctor_availability_facility`;
ALTER TABLE `doctor_details`      DROP FOREIGN KEY `doctor_details_facility`;
ALTER TABLE `email_configuration` DROP FOREIGN KEY `email_configuration_facility`;
ALTER TABLE `email_templates`     DROP FOREIGN KEY `email_template_facility`;
ALTER TABLE `facility_holiday`    DROP FOREIGN KEY `fk_facility_holiday_facility`;
ALTER TABLE `sms_template`        DROP FOREIGN KEY `sms_template_facility`;
ALTER TABLE `staff_role`          DROP FOREIGN KEY `staff_role_facility`;
ALTER TABLE `visit_header`        DROP FOREIGN KEY `fk_visit_header_facility`;
ALTER TABLE `webpage`             DROP FOREIGN KEY `fk_webpage_facility`;
ALTER TABLE `whatsapp_template`   DROP FOREIGN KEY `whatsapp_template_facility`;

-- ==========================================================
-- STEP 2: MODIFY THE PARENT TABLE (INT -> BIGINT)
-- ==========================================================
ALTER TABLE `facility`
MODIFY `facility_id` BIGINT NOT NULL AUTO_INCREMENT;


ALTER TABLE `facility`
ADD COLUMN `fcty_brand_name` VARCHAR(50) NULL AFTER `fcty_name`;

