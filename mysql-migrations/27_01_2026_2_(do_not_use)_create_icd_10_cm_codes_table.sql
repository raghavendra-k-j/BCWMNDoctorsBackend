CREATE TABLE `icd10_codes` (
  `icd_code_id` bigint NOT NULL AUTO_INCREMENT,
  `icdc_icd_code` varchar(50) NOT NULL,
  `icdc_description` varchar(500) NOT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`icd_code_id`),
  UNIQUE KEY `uk_icdc_icd_code` (`icdc_icd_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


LOAD DATA INFILE 'C:/ProgramData/MySQL/MySQL Server 8.4/Uploads/icd10cm-codes-2026.txt'
INTO TABLE icd10_codes
LINES TERMINATED BY '\n'
(@full_line)
SET
    icdc_icd_code = TRIM(SUBSTRING_INDEX(@full_line, ' ', 1)),
    icdc_description = TRIM(SUBSTRING(@full_line, LOCATE(' ', @full_line) + 1)),
    created_at = NOW(),
    updated_at = NOW();
