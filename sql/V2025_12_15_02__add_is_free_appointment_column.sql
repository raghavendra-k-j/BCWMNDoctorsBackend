-- Add is_free_appointment column to appointment table
-- This column tracks whether an appointment is a free (zero-payment) appointment
-- Free appointments have no payment entity, no PG order, and no refunds on cancellation

ALTER TABLE appointment ADD COLUMN is_free_appointment BOOLEAN DEFAULT FALSE;

-- Set existing appointments as NOT free (they all have payments)
SET SQL_SAFE_UPDATES=0;
UPDATE appointment SET is_free_appointment = FALSE WHERE is_free_appointment IS NULL;
SET SQL_SAFE_UPDATES=1;

