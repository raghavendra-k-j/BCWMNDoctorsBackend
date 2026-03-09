-- Migration: Fix NULL version fields for optimistic locking
-- Date: 2025-12-15
-- Description: Sets version = 0 for all existing records that have NULL version.
--              This prevents NullPointerException when Hibernate tries to increment NULL versions.

-- Fix doctor_timeslots table
UPDATE doctor_timeslots SET version = 0 WHERE version IS NULL;

-- Fix appointment table
UPDATE appointment SET version = 0 WHERE version IS NULL;

-- Fix appt_payment table
UPDATE appt_payment SET version = 0 WHERE version IS NULL;

-- Fix appt_refund table (if exists and has NULL versions)
UPDATE appt_refund SET version = 0 WHERE version IS NULL;
