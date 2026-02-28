-- Migration: Create medical history tables
-- Description: Creates tables for medical history master, master options, patient medical history, and patient medical history options

-- Create med_history_master table
CREATE TABLE IF NOT EXISTS med_history_master (
    med_history_master_id BIGINT NOT NULL AUTO_INCREMENT,
    facility_id BIGINT NOT NULL,
    mdhm_category VARCHAR(50) NOT NULL,
    mdhm_name VARCHAR(255) NOT NULL,
    mdhm_input_type VARCHAR(50) NOT NULL,
    mdhm_display_default BOOLEAN NOT NULL,
    mdhm_display_order INT NOT NULL,
    is_active BOOLEAN NOT NULL,
    activated_at DATETIME NOT NULL,
    inactivated_at DATETIME NULL,
    inactivated_reason VARCHAR(150) NULL,
    created_by BIGINT NULL,
    created_at DATETIME NOT NULL,
    updated_by BIGINT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (med_history_master_id),
    INDEX idx_mdhm_facility_id (facility_id),
    INDEX idx_mdhm_category (mdhm_category),
    INDEX idx_mdhm_is_active (is_active),
    UNIQUE INDEX idx_mdhm_category_name_facility (mdhm_category, mdhm_name, facility_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create med_history_master_option table
CREATE TABLE IF NOT EXISTS med_history_master_option (
    med_history_master_option_id BIGINT NOT NULL AUTO_INCREMENT,
    med_history_master_id BIGINT NOT NULL,
    mhmo_name VARCHAR(255) NOT NULL,
    mhmo_display_order INT NOT NULL,
    is_active BOOLEAN NOT NULL,
    activated_at DATETIME NOT NULL,
    inactivated_at DATETIME NULL,
    inactivated_reason VARCHAR(150) NULL,
    created_by BIGINT NULL,
    created_at DATETIME NOT NULL,
    updated_by BIGINT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (med_history_master_option_id),
    INDEX idx_mhmo_master_id (med_history_master_id),
    INDEX idx_mhmo_is_active (is_active),
    CONSTRAINT fk_mhmo_med_history_master
        FOREIGN KEY (med_history_master_id)
        REFERENCES med_history_master(med_history_master_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create patient_med_history table
CREATE TABLE IF NOT EXISTS patient_med_history (
    patient_med_history_id BIGINT NOT NULL AUTO_INCREMENT,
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

-- Create patient_med_history_option table (join table)
CREATE TABLE IF NOT EXISTS patient_med_history_option (
    patient_med_history_option_id BIGINT NOT NULL AUTO_INCREMENT,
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
