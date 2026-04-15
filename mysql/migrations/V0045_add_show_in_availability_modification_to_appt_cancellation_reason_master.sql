ALTER TABLE `appointment_cancellation_reason_master`
    ADD COLUMN `acrm_show_in_availability_modification` BOOLEAN NOT NULL DEFAULT FALSE
    COMMENT 'Whether this reason can be used while modifying doctor availability.';

ALTER TABLE `appointment_cancellation_reason_master`
    ADD COLUMN `acrm_availability_modification_display_order` INT NULL
    COMMENT 'Display order for availability modification reason lists.';

UPDATE `appointment_cancellation_reason_master`
SET `acrm_show_in_availability_modification` = TRUE,
    `acrm_availability_modification_display_order` = 10
WHERE `appt_cancellation_reason_code` = 'DOCTOR_NOT_AVAILABLE';

UPDATE `appointment_cancellation_reason_master`
SET `acrm_show_in_availability_modification` = FALSE,
    `acrm_availability_modification_display_order` = NULL
WHERE `appt_cancellation_reason_code` <> 'DOCTOR_NOT_AVAILABLE';

CREATE INDEX `idx_acrm_facility_avail_mod_order`
    ON `appointment_cancellation_reason_master` (`facility_id`, `acrm_show_in_availability_modification`, `acrm_availability_modification_display_order`, `acrm_label`);
