-- Migration: Add facility_id to med_history_master table
-- Description: Adds facility_id column to support facility-specific medical history master data

-- Add facility_id column (NOT NULL since no existing data)
ALTER TABLE med_history_master
ADD COLUMN facility_id BIGINT NOT NULL AFTER med_history_master_id;

-- Add index for facility filtering
CREATE INDEX idx_mdhm_facility_id ON med_history_master(facility_id);

-- Add composite unique index for category + name + facilityId
CREATE UNIQUE INDEX idx_mdhm_category_name_facility ON med_history_master(mdhm_category, mdhm_name, facility_id);
