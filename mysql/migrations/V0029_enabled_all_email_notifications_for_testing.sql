-- Disable safe updates for this session
SET SQL_SAFE_UPDATES = 0;

-- Update all records to enable email
UPDATE notification_channel_master
SET ntcm_email_enabled = 1;

-- Re-enable safe updates to protect against accidental future wipes
SET SQL_SAFE_UPDATES = 1;