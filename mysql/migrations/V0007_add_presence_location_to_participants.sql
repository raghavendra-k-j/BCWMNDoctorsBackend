-- Migration: Add presence_location column to appointment_meeting_participant table
-- This column tracks whether the participant is OFFLINE, IN_LOBBY, or IN_CALL

-- Step 1: Add the new column
ALTER TABLE appointment_meeting_participant 
ADD COLUMN ampt_presence_location VARCHAR(20) DEFAULT 'OFFLINE' AFTER ampt_is_live;

-- Step 2: Migrate existing data based on is_live status
-- If is_live is true, assume they were in a call; otherwise, set to OFFLINE
SET SQL_SAFE_UPDATES = 0;
UPDATE appointment_meeting_participant 
SET ampt_presence_location = CASE 
    WHEN ampt_is_live = 1 THEN 'IN_CALL' 
    ELSE 'OFFLINE' 
END;
SET SQL_SAFE_UPDATES = 1;

