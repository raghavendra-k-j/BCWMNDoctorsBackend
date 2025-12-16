CREATE TABLE appt_reschedule_history (
    reschedule_history_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    appointment_id BIGINT NOT NULL,

    -- Previous slot details (nullable to support slot deletion)
    prev_slot_id BIGINT NULL,
    prev_starts_at DATETIME NULL,
    prev_ends_at DATETIME NULL,
    prev_doctor_id BIGINT NULL,

    -- New slot details (nullable to support slot deletion)
    new_slot_id BIGINT NULL,
    new_starts_at DATETIME NULL,
    new_ends_at DATETIME NULL,
    new_doctor_id BIGINT NULL,

    -- Reschedule metadata
    reschedule_reason VARCHAR(500) NULL,
    rescheduled_by BIGINT NULL,
    rescheduled_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Foreign key constraint
    CONSTRAINT fk_reschedule_history_appt
        FOREIGN KEY (appointment_id)
        REFERENCES appointment(appointment_id)
        ON DELETE CASCADE,

    -- Index for efficient lookup by appointment
    INDEX idx_reschedule_history_appt_id (appointment_id),
    INDEX idx_reschedule_history_rescheduled_at (rescheduled_at)
);


-- For Quick LookUp for Slot Release Feature
ALTER TABLE appointment
ADD COLUMN hold_expires_at DATETIME NULL

-- For Quick LookUp for Slot Release Feature
ALTER TABLE doctor_timeslots
ADD COLUMN hold_expires_at DATETIME NULL;

-- To link slots to appointments directly
ALTER TABLE doctor_timeslots
ADD COLUMN appointment_id BIGINT NULL;




