-- ============================================================================
-- Meeting Participant Security Feature - Database Migration Scripts
-- Date: 2026-01-11
-- ============================================================================

-- ============================================================================
-- PART 1: Create new meeting_participant table
-- ============================================================================

CREATE TABLE IF NOT EXISTS meeting_participant (
    meeting_participant_id VARCHAR(32) PRIMARY KEY,
    meeting_id BIGINT NOT NULL,
    staff_id BIGINT NULL,
    patient_id BIGINT NULL,
    session_token VARCHAR(32) NULL,
    joined_at TIMESTAMP NULL,
    left_at TIMESTAMP NULL,
    last_active_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_meeting_participant_meeting 
        FOREIGN KEY (meeting_id) REFERENCES appointment_meeting(appointment_meeting_id),
    CONSTRAINT fk_meeting_participant_staff 
        FOREIGN KEY (staff_id) REFERENCES staff(staff_id),
    CONSTRAINT fk_meeting_participant_patient 
        FOREIGN KEY (patient_id) REFERENCES patient(patient_id)
);

-- Index for session token lookups (primary lookup method)
CREATE INDEX idx_meeting_participant_session_token ON meeting_participant(session_token);

-- Index for meeting ID lookups
CREATE INDEX idx_meeting_participant_meeting_id ON meeting_participant(meeting_id);

-- Composite index for participant ID + session token validation
CREATE INDEX idx_meeting_participant_id_token ON meeting_participant(meeting_participant_id, session_token);


-- ============================================================================
-- PART 2: Modify appointment_meeting table
-- ============================================================================

-- Add new columns
ALTER TABLE appointment_meeting 
    ADD COLUMN IF NOT EXISTS meeting_uid VARCHAR(32) NULL;

ALTER TABLE appointment_meeting 
    ADD COLUMN IF NOT EXISTS started_at TIMESTAMP NULL;

ALTER TABLE appointment_meeting 
    ADD COLUMN IF NOT EXISTS ended_at TIMESTAMP NULL;

-- Index for meeting_uid lookups
CREATE INDEX IF NOT EXISTS idx_appointment_meeting_uid ON appointment_meeting(meeting_uid);


-- ============================================================================
-- PART 3: Drop old link columns (CAUTION: Run after migrating existing data)
-- ============================================================================

-- WARNING: Only run these after migrating any existing meeting links to the 
-- new meeting_participant table structure. If you have existing appointments 
-- with meeting links, you'll need to migrate them first.

-- Uncomment when ready to drop old columns:
-- ALTER TABLE appointment_meeting DROP COLUMN IF EXISTS doctor_link;
-- ALTER TABLE appointment_meeting DROP COLUMN IF EXISTS co_host_link;
-- ALTER TABLE appointment_meeting DROP COLUMN IF EXISTS patient_link;
-- ALTER TABLE appointment_meeting DROP COLUMN IF EXISTS co_participant_link;


-- ============================================================================
-- PART 4: Data Migration (Optional - if you have existing data)
-- ============================================================================

-- This script migrates existing link-based appointments to the new participant model
-- Only run if you have existing confirmed appointments that need migration

/*
-- Migration script for existing appointment meetings
INSERT INTO meeting_participant (meeting_participant_id, meeting_id, staff_id, patient_id, session_token, created_at, updated_at)
SELECT 
    REPLACE(UUID()::text, '-', '') as meeting_participant_id,
    am.appointment_meeting_id as meeting_id,
    a.doctor_id as staff_id,
    NULL as patient_id,
    REPLACE(UUID()::text, '-', '') as session_token,
    CURRENT_TIMESTAMP as created_at,
    CURRENT_TIMESTAMP as updated_at
FROM appointment_meeting am
INNER JOIN appointment a ON am.appointment_id = a.appointment_id
WHERE NOT EXISTS (
    SELECT 1 FROM meeting_participant mp 
    WHERE mp.meeting_id = am.appointment_meeting_id AND mp.staff_id = a.doctor_id
);

-- Insert patient participants for existing meetings
INSERT INTO meeting_participant (meeting_participant_id, meeting_id, staff_id, patient_id, session_token, created_at, updated_at)
SELECT 
    REPLACE(UUID()::text, '-', '') as meeting_participant_id,
    am.appointment_meeting_id as meeting_id,
    NULL as staff_id,
    a.patient_id as patient_id,
    REPLACE(UUID()::text, '-', '') as session_token,
    CURRENT_TIMESTAMP as created_at,
    CURRENT_TIMESTAMP as updated_at
FROM appointment_meeting am
INNER JOIN appointment a ON am.appointment_id = a.appointment_id
WHERE NOT EXISTS (
    SELECT 1 FROM meeting_participant mp 
    WHERE mp.meeting_id = am.appointment_meeting_id AND mp.patient_id = a.patient_id
);

-- Generate meeting_uid for existing meetings that don't have one
UPDATE appointment_meeting 
SET meeting_uid = REPLACE(UUID()::text, '-', '')
WHERE meeting_uid IS NULL;
*/
