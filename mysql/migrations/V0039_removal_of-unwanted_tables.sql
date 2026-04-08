DROP TABLE `messaging_channel_master`;
DROP TABLE `messaging_template`;
DROP TABLE `sms_template`;
DROP TABLE `whatsapp_template`;

ALTER TABLE `appoinment_cancellation_reason_master`
RENAME TO  `appointment_cancellation_reason_master`;
