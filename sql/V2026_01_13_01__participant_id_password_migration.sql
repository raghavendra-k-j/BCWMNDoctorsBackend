-- ============================================================================
-- Meeting Participant Schema Migration
-- Date: 2026-01-13
-- Description: 
--   1. Changes meeting_participant_id from VARCHAR(32) to BIGINT with AUTO_INCREMENT
--   2. Adds password column for participant authentication
--   3. Adds is_live column to track active meeting sessions
-- Note: No existing data to migrate - clean schema change
-- ============================================================================

-- ============================================================================
-- STEP 1: Drop existing primary key and old column
-- ============================================================================

-- Drop the existing primary key constraint
ALTER TABLE meeting_participant 
    DROP PRIMARY KEY;

-- Drop the old VARCHAR meeting_participant_id column
ALTER TABLE meeting_participant 
    DROP COLUMN meeting_participant_id;

-- ============================================================================
-- STEP 2: Add new BIGINT AUTO_INCREMENT primary key
-- ============================================================================

-- Add new BIGINT AUTO_INCREMENT primary key
ALTER TABLE meeting_participant 
    ADD COLUMN meeting_participant_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY FIRST;

-- ============================================================================
-- STEP 3: Add password column
-- ============================================================================

-- Add password column after meeting_id for participant authentication
ALTER TABLE meeting_participant 
    ADD COLUMN password VARCHAR(16) NULL AFTER meeting_id;

-- ============================================================================
-- STEP 4: Add is_live column
-- ============================================================================

-- Add is_live column to track active meeting sessions
ALTER TABLE meeting_participant 
    ADD COLUMN is_live BOOLEAN DEFAULT FALSE AFTER last_active_at;

-- ============================================================================
-- STEP 5: Create indexes for performance
-- ============================================================================

-- Index for id + password lookup (used in authentication)
CREATE INDEX idx_meeting_participant_id_password ON meeting_participant(meeting_participant_id, password);

-- Indexes for active meeting lookup by staff or patient
CREATE INDEX idx_meeting_participant_staff_live ON meeting_participant(staff_id, is_live);
CREATE INDEX idx_meeting_participant_patient_live ON meeting_participant(patient_id, is_live);

-- ============================================================================
-- STEP 6: Generate passwords for existing participants
-- ============================================================================

-- Generate 8-character alphanumeric passwords for any existing participants with NULL password

SET SQL_SAFE_UPDATES = 0;

UPDATE meeting_participant 
SET password = LOWER(SUBSTRING(MD5(CONCAT(RAND(), meeting_participant_id, NOW())), 1, 8))
WHERE password IS NULL;

SET SQL_SAFE_UPDATES = 1;

-- ============================================================================
-- VERIFICATION: Check schema
-- ============================================================================

-- Uncomment to verify:
-- DESCRIBE meeting_participant;
-- SELECT meeting_participant_id, password, is_live FROM meeting_participant;

