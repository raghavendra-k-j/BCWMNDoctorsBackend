ALTER TABLE `facility`
DROP COLUMN `fcty_longitude`,
DROP COLUMN `fcty_latitude`,
CHANGE COLUMN `fcty_email` `fcty_email` VARCHAR(60) NULL DEFAULT NULL ,
CHANGE COLUMN `fcty_teleconsultation_phone` `fcty_teleconsultation_phone` VARCHAR(15) NULL DEFAULT NULL ,
CHANGE COLUMN `activated_at` `activated_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `inactivated_at` `inactivated_at` DATETIME NULL DEFAULT NULL ,
CHANGE COLUMN `inactivated_reason` `inactivated_reason` VARCHAR(150) NULL DEFAULT NULL ,
CHANGE COLUMN `created_by` `created_by` BIGINT NULL DEFAULT NULL ,
CHANGE COLUMN `updated_by` `updated_by` BIGINT NULL DEFAULT NULL ;


ALTER TABLE `facility`
CHANGE COLUMN `fcty_name` `fcty_name` VARCHAR(200) NULL DEFAULT NULL ,
CHANGE COLUMN `fcty_type` `fcty_type` ENUM('CLINIC', 'HOSPITAL') NULL DEFAULT NULL ,
CHANGE COLUMN `fcty_logo` `fcty_logo` VARCHAR(255) NULL DEFAULT NULL ,
CHANGE COLUMN `fcty_website` `fcty_website` VARCHAR(120) NULL DEFAULT NULL ;



-- Disable safe updates temporarily to allow bulk updates
SET SQL_SAFE_UPDATES = 0;

-- 1. Fix Strings: Set NULL string fields to empty string '' or 'Unknown'
UPDATE facility SET fcty_name = 'Unknown' WHERE fcty_name IS NULL;
UPDATE facility SET fcty_address_line1 = 'Unknown' WHERE fcty_address_line1 IS NULL;
UPDATE facility SET fcty_city = 'Unknown' WHERE fcty_city IS NULL;
UPDATE facility SET fcty_state = 'Unknown' WHERE fcty_state IS NULL;
UPDATE facility SET fcty_pincode = '000000' WHERE fcty_pincode IS NULL;
UPDATE facility SET fcty_country = 'India' WHERE fcty_country IS NULL;
UPDATE facility SET fcty_teleconsultation_phone = '' WHERE fcty_teleconsultation_phone IS NULL;

-- 2. Fix Enums: Set NULL type to a default valid Enum value
UPDATE facility SET fcty_type = 'CLINIC' WHERE fcty_type IS NULL;

-- 3. Fix Booleans: Set NULL is_active to 1 (True) or 0 (False)
UPDATE facility SET is_active = 1 WHERE is_active IS NULL;

-- 4. Fix Dates: Set NULL dates to NOW()
UPDATE facility SET activated_at = NOW() WHERE activated_at IS NULL;
UPDATE facility SET created_at = NOW() WHERE created_at IS NULL;
UPDATE facility SET updated_at = NOW() WHERE updated_at IS NULL;

-- Re-enable safe updates
SET SQL_SAFE_UPDATES = 1;



ALTER TABLE `facility`
CHANGE COLUMN `fcty_name` `fcty_name` VARCHAR(200) NOT NULL ,
CHANGE COLUMN `fcty_type` `fcty_type` ENUM('CLINIC', 'HOSPITAL') NOT NULL ,
CHANGE COLUMN `fcty_address_line1` `fcty_address_line1` VARCHAR(200) NOT NULL ,
CHANGE COLUMN `fcty_city` `fcty_city` VARCHAR(100) NOT NULL ,
CHANGE COLUMN `fcty_state` `fcty_state` VARCHAR(100) NOT NULL ,
CHANGE COLUMN `fcty_pincode` `fcty_pincode` VARCHAR(6) NOT NULL ,
CHANGE COLUMN `fcty_country` `fcty_country` VARCHAR(50) NOT NULL ,
CHANGE COLUMN `fcty_teleconsultation_phone` `fcty_teleconsultation_phone` VARCHAR(15) NOT NULL ,
CHANGE COLUMN `is_active` `is_active` TINYINT(1) NOT NULL ,
CHANGE COLUMN `activated_at` `activated_at` DATETIME NOT NULL ,
CHANGE COLUMN `created_at` `created_at` DATETIME NOT NULL ,
CHANGE COLUMN `updated_at` `updated_at` DATETIME NOT NULL ;


ALTER TABLE `facility`
DROP COLUMN `fcty_code`;


-- 1. Turn off safe update mode temporarily
SET SQL_SAFE_UPDATES = 0;

-- 2. Update the null values
UPDATE `facility`
SET `fcty_brand_name` = 'Brand Name'
WHERE `fcty_brand_name` IS NULL;

-- 3. Turn safe mode back on (optional, but good practice)
SET SQL_SAFE_UPDATES = 1;

ALTER TABLE `facility`
CHANGE COLUMN `fcty_brand_name` `fcty_brand_name` VARCHAR(50) NOT NULL;
