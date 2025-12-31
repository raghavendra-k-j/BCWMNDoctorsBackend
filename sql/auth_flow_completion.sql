-- Added action_id for tracking
-- Added otp_delivery_status and otp_delivery_fail_reason for better monitoring of OTP delivery
-- Changed code_hash to code for testing purposes
-- Made ip_address and user_agent length mandatory for improved logging
ALTER TABLE `verification`
ADD COLUMN `action_id` VARCHAR(32) NOT NULL AFTER `patient_id`,
ADD COLUMN `otp_delivery_status` VARCHAR(45) NOT NULL AFTER `attempts`,
ADD COLUMN `otp_delivery_fail_reason` TEXT NULL AFTER `otp_delivery_status`,
CHANGE COLUMN `code_hash` `code` VARCHAR(10) NOT NULL ,
CHANGE COLUMN `ip_address` `ip_address` VARCHAR(45) NOT NULL ,
CHANGE COLUMN `user_agent` `user_agent` VARCHAR(500) NOT NULL;
