DROP TABLE IF EXISTS icd_code;

CREATE TABLE icd_code (
    icd_code_id INT AUTO_INCREMENT PRIMARY KEY,
    icdc_code VARCHAR(50) NOT NULL,
    icdc_title VARCHAR(5000) NOT NULL,
    icdc_version VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);