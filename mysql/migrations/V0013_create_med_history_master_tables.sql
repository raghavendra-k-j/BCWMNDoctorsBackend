-- Migration: Create medical history master tables
-- Description: Creates tables for medical history master data and options

-- Create med_history_master table
CREATE TABLE IF NOT EXISTS med_history_master (
    med_history_master_id BIGINT NOT NULL,
    mdhm_category VARCHAR(50) NOT NULL,
    mdhm_name VARCHAR(255) NOT NULL,
    mdhm_input_type VARCHAR(50) NOT NULL,
    mdhm_display_default BOOLEAN NOT NULL,
    mdhm_display_order INT NOT NULL,
    is_active BOOLEAN NOT NULL,
    activated_at DATETIME NOT NULL,
    inactivated_at DATETIME NULL,
    inactive_reason VARCHAR(150) NULL,
    created_by BIGINT NULL,
    created_at DATETIME NOT NULL,
    updated_by BIGINT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (med_history_master_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create med_history_master_option table
CREATE TABLE IF NOT EXISTS med_history_master_option (
    med_history_master_option_id BIGINT NOT NULL,
    med_history_master_id BIGINT NOT NULL,
    mhmo_name VARCHAR(255) NOT NULL,
    mhmo_display_order INT NOT NULL,
    is_active BOOLEAN NOT NULL,
    activated_at DATETIME NOT NULL,
    inactivated_at DATETIME NULL,
    inactive_reason VARCHAR(150) NULL,
    created_by BIGINT NULL,
    created_at DATETIME NOT NULL,
    updated_by BIGINT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (med_history_master_option_id),
    INDEX idx_mhmo_master_id (med_history_master_id),
    CONSTRAINT fk_mhmo_med_history_master
        FOREIGN KEY (med_history_master_id)
        REFERENCES med_history_master(med_history_master_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add index on category for filtering
CREATE INDEX idx_mdhm_category ON med_history_master(mdhm_category);

-- Add index on is_active for active filtering
CREATE INDEX idx_mdhm_is_active ON med_history_master(is_active);
CREATE INDEX idx_mhmo_is_active ON med_history_master_option(is_active);
