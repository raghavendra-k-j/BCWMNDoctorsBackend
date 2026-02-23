-- Migration: Create patient medical history tables
-- Description: Creates tables for patient medical history data storage

-- Create patient_med_history table
CREATE TABLE IF NOT EXISTS patient_med_history (
    patient_med_history_id BIGINT NOT NULL,
    med_history_master_id BIGINT NOT NULL,
    patient_id VARCHAR(20) NOT NULL,
    visit_category VARCHAR(50) NOT NULL,
    visit_id BIGINT NULL,
    pregnancy_episode_id BIGINT NULL,
    pmdh_text_value VARCHAR(500) NULL,
    pmdh_since VARCHAR(255) NULL,
    pmdh_notes VARCHAR(500) NULL,
    pmed_is_risk BOOLEAN NOT NULL,
    pmed_plan_of_management VARCHAR(500) NULL,
    created_by BIGINT NULL,
    created_at DATETIME NOT NULL,
    updated_by BIGINT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (patient_med_history_id),
    INDEX idx_pmh_patient_id (patient_id),
    INDEX idx_pmh_med_history_master_id (med_history_master_id),
    INDEX idx_pmh_visit_category (visit_category),
    INDEX idx_pmh_visit_id (visit_id),
    INDEX idx_pmh_pregnancy_episode_id (pregnancy_episode_id),
    CONSTRAINT fk_pmh_med_history_master
        FOREIGN KEY (med_history_master_id)
        REFERENCES med_history_master(med_history_master_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create patient_med_history_option table
CREATE TABLE IF NOT EXISTS patient_med_history_option (
    patient_med_history_option_id BIGINT NOT NULL,
    med_history_master_option_id BIGINT NOT NULL,
    patient_med_history_id BIGINT NOT NULL,
    PRIMARY KEY (patient_med_history_option_id),
    INDEX idx_pmho_med_history_master_option_id (med_history_master_option_id),
    INDEX idx_pmho_patient_med_history_id (patient_med_history_id),
    CONSTRAINT fk_pmho_med_history_master_option
        FOREIGN KEY (med_history_master_option_id)
        REFERENCES med_history_master_option(med_history_master_option_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_pmho_patient_med_history
        FOREIGN KEY (patient_med_history_id)
        REFERENCES patient_med_history(patient_med_history_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
