-- Add new consent columns to staff table
ALTER TABLE `facility_staff`
ADD COLUMN consent_accepted TINYINT(1) DEFAULT NULL COMMENT 'Indicates if user has accepted consent',
ADD COLUMN consent_accepted_meta_data JSON NULL COMMENT 'Stores IP address and User-Agent of consent acceptance';

-- Add new consent columns to patient table
ALTER TABLE patient
ADD COLUMN consent_accepted TINYINT(1) DEFAULT NULL COMMENT 'Indicates if user has accepted consent',
ADD COLUMN consent_accepted_meta_data JSON NULL COMMENT 'Stores IP address and User-Agent of consent acceptance';

-- Remove TAC columns from patient table (redundant)
ALTER TABLE patient
DROP COLUMN tac_accepted,
DROP COLUMN tac_accepted_at;

-- Rearranged Columns
ALTER TABLE `facility_staff`
CHANGE COLUMN `consent_accepted` `consent_accepted` TINYINT(1) NULL DEFAULT NULL COMMENT 'Indicates if user has accepted consent' AFTER `fstf_mobile_verification_skipped_at`,
CHANGE COLUMN `consent_accepted_meta_data` `consent_accepted_meta_data` JSON NULL DEFAULT NULL COMMENT 'Stores IP address and User-Agent of consent acceptance' AFTER `consent_accepted_at`;

-- Rearranged Columns
ALTER TABLE `patient`
CHANGE COLUMN `consent_accepted` `consent_accepted` TINYINT(1) NULL DEFAULT NULL COMMENT 'Indicates if user has accepted consent' AFTER `pati_regtime`,
CHANGE COLUMN `consent_accepted_meta_data` `consent_accepted_meta_data` JSON NULL DEFAULT NULL COMMENT 'Stores IP address and User-Agent of consent acceptance' AFTER `consent_accepted`;

-- Rename the columns to match original columns in the excel sheet
ALTER TABLE `facility_staff`
RENAME COLUMN `consent_accepted` TO `tac_accepted`,
RENAME COLUMN `consent_accepted_version` TO `tac_accepted_version`,
RENAME COLUMN `consent_accepted_at` TO `tac_accepted_at`,
RENAME COLUMN `consent_accepted_meta_data` TO `tac_accepted_meta_data`;

-- Rename the columns to match original columns in the excel sheet
ALTER TABLE `patient`
RENAME COLUMN `consent_accepted` TO `tac_accepted`,
RENAME COLUMN `consent_accepted_version` TO `tac_accepted_version`,
RENAME COLUMN `consent_accepted_at` TO `tac_accepted_at`,
RENAME COLUMN `consent_accepted_meta_data` TO `tac_accepted_meta_data`;



-- UPDATE tac_accepted to 1 for all existing records where tac_accepted_at is not null
UPDATE `facility_staff`
SET tac_accepted = 1
WHERE tac_accepted_at IS NOT NULL;

-- UPDATE tac_accepted to 1 for all existing records where tac_accepted_at is not null
UPDATE patient
SET tac_accepted = 1
WHERE tac_accepted_at IS NOT NULL;


ALTER TABLE `patient`
CHANGE COLUMN `tac_accepted_version` `tac_accepted_version` INT NULL DEFAULT NULL AFTER `tac_accepted`,
CHANGE COLUMN `tac_accepted_at` `tac_accepted_at` DATETIME NULL DEFAULT NULL AFTER `tac_accepted_version`;

