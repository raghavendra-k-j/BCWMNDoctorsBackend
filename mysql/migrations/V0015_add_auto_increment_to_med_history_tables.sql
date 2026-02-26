-- Migration: Add AUTO_INCREMENT to medical history tables
-- Description: Adds the AUTO_INCREMENT attribute to the primary keys of the 4 medical history tables which were missed in V0013

-- Disable foreign key checks to allow modifying columns that are part of FKs
SET FOREIGN_KEY_CHECKS = 0;

ALTER TABLE med_history_master 
    MODIFY COLUMN med_history_master_id BIGINT NOT NULL AUTO_INCREMENT;

ALTER TABLE med_history_master_option 
    MODIFY COLUMN med_history_master_option_id BIGINT NOT NULL AUTO_INCREMENT;

ALTER TABLE patient_med_history 
    MODIFY COLUMN patient_med_history_id BIGINT NOT NULL AUTO_INCREMENT;

ALTER TABLE patient_med_history_option 
    MODIFY COLUMN patient_med_history_option_id BIGINT NOT NULL AUTO_INCREMENT;

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;
