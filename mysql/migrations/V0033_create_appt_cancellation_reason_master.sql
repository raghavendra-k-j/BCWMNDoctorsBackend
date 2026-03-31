CREATE TABLE IF NOT EXISTS `appoinment_cancellation_reason_master` (
    `appointment_cancellation_reason_master_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key for the facility-specific cancellation reason row.',
    `facility_id` BIGINT NOT NULL COMMENT 'Facility to which this cancellation reason configuration belongs.',
    `appt_cancellation_reason_code` VARCHAR(50) NOT NULL COMMENT 'Stable cancellation reason code used by API.',
    `acrm_label` VARCHAR(200) NOT NULL COMMENT 'Display label shown in the client application.',
    `acrm_show_to_staff` BOOLEAN NOT NULL COMMENT 'Whether the reason is selectable in staff cancellation flows.',
    `acrm_show_to_patient` BOOLEAN NOT NULL COMMENT 'Whether the reason is selectable in patient cancellation flows.',
    `acrm_staff_display_order` INT NULL COMMENT 'Display order for staff-facing reason lists.',
    `acrm_patient_display_order` INT NULL COMMENT 'Display order for patient-facing reason lists.',
    `acrm_refund_policy` TEXT NOT NULL COMMENT 'Serialized refund policy JSON for the reason.',
    `created_at` DATETIME NULL COMMENT 'Record creation timestamp.',
    `created_by` BIGINT NULL COMMENT 'Staff user ID that created the master row.',
    `updated_at` DATETIME NULL COMMENT 'Record last update timestamp.',
    `updated_by` BIGINT NULL COMMENT 'Staff user ID that last updated the master row.',
    `is_active` BOOLEAN NOT NULL COMMENT 'Whether the reason master row is active and available for use.',
    PRIMARY KEY (`appointment_cancellation_reason_master_id`)
) COMMENT='Facility-wise master table for appointment cancellation reasons, visibility, display order, and refund-policy mapping.';

ALTER TABLE `appointment_cancellation`
    ADD COLUMN `appt_cancellation_reason_code` VARCHAR(50) NULL;

CREATE UNIQUE INDEX `uq_acrm_facility_reason_code`
    ON `appoinment_cancellation_reason_master` (`facility_id`, `appt_cancellation_reason_code`);

CREATE INDEX `idx_acrm_facility_staff_order`
    ON `appoinment_cancellation_reason_master` (`facility_id`, `acrm_show_to_staff`, `acrm_staff_display_order`);

CREATE INDEX `idx_acrm_facility_patient_order`
    ON `appoinment_cancellation_reason_master` (`facility_id`, `acrm_show_to_patient`, `acrm_patient_display_order`);

INSERT INTO `appoinment_cancellation_reason_master` (
    `facility_id`,
    `appt_cancellation_reason_code`,
    `acrm_label`,
    `acrm_show_to_staff`,
    `acrm_show_to_patient`,
    `acrm_staff_display_order`,
    `acrm_patient_display_order`,
    `acrm_refund_policy`,
    `created_at`,
    `updated_at`,
    `is_active`
)
SELECT
    f.`facility_id`,
    reason_seed.`appt_cancellation_reason_code`,
    reason_seed.`acrm_label`,
    reason_seed.`acrm_show_to_staff`,
    reason_seed.`acrm_show_to_patient`,
    reason_seed.`acrm_staff_display_order`,
    reason_seed.`acrm_patient_display_order`,
    reason_seed.`acrm_refund_policy`,
    NOW(),
    NOW(),
    TRUE
FROM `facility` f
CROSS JOIN (
    SELECT 'PATIENT_NOT_AVAILABLE' AS `appt_cancellation_reason_code`, 'Patient not available' AS `acrm_label`, TRUE AS `acrm_show_to_staff`, TRUE AS `acrm_show_to_patient`, 10 AS `acrm_staff_display_order`, 10 AS `acrm_patient_display_order`, '{"type":"TIME_BASED"}' AS `acrm_refund_policy`
    UNION ALL
    SELECT 'DOCTOR_NOT_AVAILABLE', 'Doctor unavailable', TRUE, FALSE, 20, NULL, '{"type":"FIXED_PERCENTAGE","refundPercentage":100,"absorbPgFee":true}'
    UNION ALL
    SELECT 'PATIENT_NO_SHOW', 'Patient failed to attend', TRUE, FALSE, 30, NULL, '{"type":"FIXED_PERCENTAGE","refundPercentage":0,"absorbPgFee":false}'
    UNION ALL
    SELECT 'DOCTOR_NO_SHOW', 'Doctor failed to attend', TRUE, FALSE, 40, NULL, '{"type":"FIXED_PERCENTAGE","refundPercentage":100,"absorbPgFee":true}'
    UNION ALL
    SELECT 'MUTUAL_NO_SHOW', 'Both patient and doctor failed to attend', TRUE, FALSE, 50, NULL, '{"type":"FIXED_PERCENTAGE","refundPercentage":100,"absorbPgFee":true}'
    UNION ALL
    SELECT 'DOCTOR_TECHNICAL_ISSUE', 'Technical issue on doctor''s end', TRUE, FALSE, 60, NULL, '{"type":"FIXED_PERCENTAGE","refundPercentage":100,"absorbPgFee":true}'
    UNION ALL
    SELECT 'PATIENT_TECHNICAL_ISSUE', 'Technical issue on patient''s end', TRUE, FALSE, 70, NULL, '{"type":"FIXED_PERCENTAGE","refundPercentage":0,"absorbPgFee":false}'
    UNION ALL
    SELECT 'APPLICATION_ISSUE', 'Technical issue on the platform', TRUE, FALSE, 80, NULL, '{"type":"FIXED_PERCENTAGE","refundPercentage":100,"absorbPgFee":true}'
    UNION ALL
    SELECT 'UNPAID_AUTO_CANCEL', 'Cancelled due to non-payment', FALSE, FALSE, NULL, NULL, '{}'
    UNION ALL
    SELECT 'OTHER', 'Other', TRUE, FALSE, 90, NULL, '{"type":"CUSTOM_FIXED_AMOUNT"}'
) reason_seed;


ALTER TABLE `appointment_cancellation`
CHANGE COLUMN `appt_cancellation_reason_code` `appt_cancellation_reason_code` VARCHAR(50) NULL DEFAULT NULL AFTER `appointment_id`;

