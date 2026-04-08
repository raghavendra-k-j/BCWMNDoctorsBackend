DROP TABLE `messaging_channel_master`;
DROP TABLE `messaging_template`;
DROP TABLE `sms_template`;
DROP TABLE `whatsapp_template`;

ALTER TABLE `appoinment_cancellation_reason_master`
RENAME TO  `appointment_cancellation_reason_master`;

-- Remove legacy onboarding_completed column from patient table
ALTER TABLE `patient` DROP COLUMN IF EXISTS `pati_onboarding_completed`;

-- Remove legacy onboarding_completed column from staff table
ALTER TABLE `facility_staff` DROP COLUMN IF EXISTS `fstf_onboarding_completed`;
