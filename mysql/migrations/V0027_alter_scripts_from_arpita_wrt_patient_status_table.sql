CREATE TABLE `patient_status` (
  `patient_status_id` int NOT NULL AUTO_INCREMENT,
  `patient_id` varchar(50) DEFAULT NULL,
  `ptst_status` varchar(50) DEFAULT NULL,
  `ptst_pregnancy_number` int DEFAULT NULL,
  `ptst_has_risk` tinyint DEFAULT NULL,
  `created_by` varchar(50) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` varchar(50) DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`patient_status_id`)
);