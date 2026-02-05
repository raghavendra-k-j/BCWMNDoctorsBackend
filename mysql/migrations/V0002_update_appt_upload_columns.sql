SET SQL_SAFE_UPDATES = 0;

UPDATE appointment SET apts_has_records_to_upload = 0 WHERE apts_has_records_to_upload IS NULL;

ALTER TABLE appointment CHANGE apts_has_records_to_upload apts_has_medical_records_to_upload TINYINT(1) NOT NULL;
ALTER TABLE appointment ADD COLUMN apts_is_medical_records_uploaded TINYINT(1) NULL;

SET SQL_SAFE_UPDATES = 1;
