CREATE TABLE `icd10_codes` (
  `icd_code_id` bigint NOT NULL AUTO_INCREMENT,
  `icdc_icd_code` varchar(50) NOT NULL,
  `icdc_description` varchar(500) NOT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`icd_code_id`),
  UNIQUE KEY `uk_icdc_icd_code` (`icdc_icd_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;



LOAD DATA INFILE 'C:/ProgramData/MySQL/MySQL Server 8.4/Uploads/icd102019syst_codes.txt'
INTO TABLE icd10_codes
CHARACTER SET utf8mb4
FIELDS TERMINATED BY ';'
LINES TERMINATED BY '\r\n'
(@d1, @d2, @d3, @d4, @d5, @code, @d7, @d8, @description, @d10, @d11, @d12, @d13, @d14, @d15, @d16, @d17)
SET icdc_icd_code = @code, icdc_description = @description;
