-- ============================================
-- Column Renaming Migration for Appointments Module
-- Standardizing column prefixes across appointment-related tables
-- ============================================

-- 1. appointment_meeting (aptm_ → apmg_)
ALTER TABLE appointment_meeting
    CHANGE COLUMN aptm_session_first_started_at apmg_session_first_started_at DATETIME NULL,
    CHANGE COLUMN aptm_started_at apmg_started_at DATETIME NULL,
    CHANGE COLUMN aptm_ended_at apmg_ended_at DATETIME NULL;

-- 2. appointment_type_master (aptm_ → atym_)
ALTER TABLE appointment_type_master
    CHANGE COLUMN aptm_apt_type_name atym_apt_type_name VARCHAR(100) NULL,
    CHANGE COLUMN aptm_description atym_description VARCHAR(500) NULL;

-- 3. appointment_reschedule (add arsc_ prefix)
ALTER TABLE appointment_reschedule
    CHANGE COLUMN prev_slot_id arsc_prev_slot_id BIGINT NULL,
    CHANGE COLUMN prev_starts_at arsc_prev_starts_at DATETIME NULL,
    CHANGE COLUMN prev_ends_at arsc_prev_ends_at DATETIME NULL,
    CHANGE COLUMN prev_doctor_id arsc_prev_doctor_id BIGINT NULL,
    CHANGE COLUMN new_slot_id arsc_new_slot_id BIGINT NULL,
    CHANGE COLUMN new_starts_at arsc_new_starts_at DATETIME NULL,
    CHANGE COLUMN new_ends_at arsc_new_ends_at DATETIME NULL,
    CHANGE COLUMN new_doctor_id arsc_new_doctor_id BIGINT NULL,
    CHANGE COLUMN reschedule_reason arsc_reschedule_reason VARCHAR(500) NULL,
    CHANGE COLUMN rescheduled_by arsc_rescheduled_by VARCHAR(100) NOT NULL,
    CHANGE COLUMN rescheduled_by_user_type arsc_rescheduled_by_user_type VARCHAR(20) NULL,
    CHANGE COLUMN rescheduled_at arsc_rescheduled_at DATETIME NULL;

-- 4. appointment_refund (add aprf_ prefix)
ALTER TABLE appointment_refund
    CHANGE COLUMN pg_refund_id aprf_pg_refund_id VARCHAR(100) NULL,
    CHANGE COLUMN status aprf_status VARCHAR(20) NULL,
    CHANGE COLUMN refund_tier aprf_refund_tier VARCHAR(10) NULL,
    CHANGE COLUMN refund_percentage aprf_refund_percentage INT NULL,
    CHANGE COLUMN calculated_refund_amount aprf_calculated_refund_amount DECIMAL(15,2) NULL,
    CHANGE COLUMN final_refund_amount aprf_final_refund_amount DECIMAL(15,2) NULL,
    CHANGE COLUMN amount_edited_reason aprf_amount_edited_reason VARCHAR(500) NULL;
