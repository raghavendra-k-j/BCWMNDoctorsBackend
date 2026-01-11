-- Adding audit columns to messaging_template table to track creation and updates
ALTER TABLE messaging_template
ADD COLUMN created_at DATETIME(6) DEFAULT NULL,
ADD COLUMN created_by BIGINT DEFAULT NULL,
ADD COLUMN updated_at DATETIME(6) DEFAULT NULL,
ADD COLUMN updated_by BIGINT DEFAULT NULL;
