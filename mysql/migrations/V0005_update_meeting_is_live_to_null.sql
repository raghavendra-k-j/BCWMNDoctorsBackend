SET SQL_SAFE_UPDATES = 0;
UPDATE appointment_meeting_participant SET ampt_is_live = NULL;
SET SQL_SAFE_UPDATES = 1;