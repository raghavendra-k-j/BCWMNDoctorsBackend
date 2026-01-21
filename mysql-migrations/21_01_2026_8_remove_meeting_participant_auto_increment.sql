-- Remove AUTO_INCREMENT from appointment_meeting_participant table
ALTER TABLE appointment_meeting_participant MODIFY meeting_participant_id BIGINT NOT NULL;
