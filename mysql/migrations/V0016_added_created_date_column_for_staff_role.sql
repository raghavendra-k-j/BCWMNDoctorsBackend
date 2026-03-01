ALTER TABLE med_history_master
    ADD COLUMN mdhm_no_option_label    VARCHAR(100) NULL,
    ADD COLUMN mdhm_no_option_position VARCHAR(10)  NULL;


--- TODO: Remove after Arpita shared alter script for these changes
ALTER TABLE staff_role_permission
ADD COLUMN created_by VARCHAR(255);

ALTER TABLE staff_role_permission
ADD COLUMN updated_at DATETIME NULL,
ADD COLUMN updated_by BIGINT;