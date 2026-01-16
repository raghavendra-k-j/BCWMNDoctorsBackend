-- Add is_free_appointment column to appointment table
-- This column tracks whether an appointment is a free (zero-payment) appointment
-- Free appointments have no payment entity, no PG order, and no refunds on cancellation

ALTER TABLE appointment ADD COLUMN is_free_appointment BOOLEAN DEFAULT FALSE;

-- Set existing appointments as NOT free (they all have payments)
SET SQL_SAFE_UPDATES=0;
UPDATE appointment SET is_free_appointment = FALSE WHERE is_free_appointment IS NULL;
SET SQL_SAFE_UPDATES=1;

SET SQL_SAFE_UPDATES=0;
UPDATE doctor_timeslots SET version = 0 WHERE version IS NULL;
SET SQL_SAFE_UPDATES=1;

-- Rearrange columns in doctor_timeslots table for better logical grouping
ALTER TABLE `doctor_timeslots`
CHANGE COLUMN `appointment_id` `appointment_id` BIGINT NULL DEFAULT NULL AFTER `dtsl_status`,
CHANGE COLUMN `hold_expires_at` `hold_expires_at` DATETIME NULL DEFAULT NULL AFTER `appointment_id`;

