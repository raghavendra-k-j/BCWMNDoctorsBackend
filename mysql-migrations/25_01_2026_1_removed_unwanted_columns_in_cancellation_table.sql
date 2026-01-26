ALTER TABLE `appointment_cancellation`
DROP COLUMN `apcl_refund_notes`,
DROP COLUMN `apcl_refund_amount_edited_reason`,
DROP COLUMN `apcl_final_refund_amount`,
CHANGE COLUMN `apcl_calculated_refund_amount` `apcl_refund_amount` DECIMAL(10,2) NULL DEFAULT NULL ;

ALTER TABLE `appointment_cancellation`
CHANGE COLUMN `apcl_cancelled_by_user_type` `apcl_cancelled_by_user_type` VARCHAR(20) NULL DEFAULT NULL AFTER `apcl_is_system_initiated`;

