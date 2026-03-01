--- TODO: Remove after Arpita shared alter script for these changes
ALTER TABLE staff_role_permission
ADD COLUMN created_by VARCHAR(255);

ALTER TABLE staff_role_permission
ADD COLUMN updated_at DATETIME NULL,
ADD COLUMN updated_by BIGINT;