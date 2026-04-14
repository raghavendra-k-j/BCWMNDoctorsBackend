SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE `patient_med_history`;
TRUNCATE `patient_med_history_option`;
TRUNCATE `med_history_master`;
TRUNCATE `med_history_master_option`;

SET FOREIGN_KEY_CHECKS = 1;


-- Set environment variables for the inserts
SET @facility_id = 1001;
SET @created_by = 1;
SET @now = NOW();

-- ==============================================================================
-- PART 1: PAST MEDICAL HISTORY
-- ==============================================================================
SET @category = 'PAST_MEDICAL_HISTORY';

-- 1. Diabetes
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Diabetes', 'SINGLE_SELECT', 1, 1, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Type 1', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'Type 2', 3, 1, @now, @created_by, @now, @now),
(@master_id, 'GDM', 4, 1, @now, @created_by, @now, @now);

-- 2. Hypertension
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Hypertension', 'SINGLE_SELECT', 1, 2, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Essential', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'Others', 3, 1, @now, @created_by, @now, @now);

-- 3. Thyroid
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Thyroid', 'SINGLE_SELECT', 1, 3, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Hypo', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'Hyper', 3, 1, @now, @created_by, @now, @now),
(@master_id, 'Others', 4, 1, @now, @created_by, @now, @now);

-- 4. Asthma
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Asthma', 'SINGLE_SELECT', 1, 4, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Well Ctlred', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'Partially', 3, 1, @now, @created_by, @now, @now),
(@master_id, 'Un controlled', 4, 1, @now, @created_by, @now, @now);

-- 5. Cardiac Problems
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Cardiac Problems', 'SINGLE_SELECT', 1, 5, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'CHD', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'RHD', 3, 1, @now, @created_by, @now, @now),
(@master_id, 'PPCM', 4, 1, @now, @created_by, @now, @now),
(@master_id, 'Others', 5, 1, @now, @created_by, @now, @now);

-- 6. Epilepsy
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Epilepsy', 'SINGLE_SELECT', 1, 6, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 7. TB
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'TB', 'SINGLE_SELECT', 1, 7, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 8. Psychiatric problems
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Psychiatric problems', 'SINGLE_SELECT', 1, 8, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'On Going', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'Past', 3, 1, @now, @created_by, @now, @now),
(@master_id, 'Others', 4, 1, @now, @created_by, @now, @now);

-- 9. Past Cervical screening
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Past Cervical screening', 'SINGLE_SELECT', 1, 9, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Normal', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Abnormal', 2, 1, @now, @created_by, @now, @now);

-- 10. Migraine
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Migraine', 'SINGLE_SELECT', 1, 10, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 11. Blood transfusion
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Blood transfusion', 'SINGLE_SELECT', 1, 11, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 12. Thromboembolism
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Thromboembolism', 'SINGLE_SELECT', 1, 12, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'PE', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'DVT', 3, 1, @now, @created_by, @now, @now),
(@master_id, 'CVT', 4, 1, @now, @created_by, @now, @now);

-- 13. Previous contraception
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Previous contraception', 'SINGLE_SELECT', 1, 13, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Natural', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'Barrier', 3, 1, @now, @created_by, @now, @now),
(@master_id, 'Cu-T', 4, 1, @now, @created_by, @now, @now),
(@master_id, 'IUD(Mirena)', 5, 1, @now, @created_by, @now, @now),
(@master_id, 'Implant', 6, 1, @now, @created_by, @now, @now),
(@master_id, 'Injectables', 7, 1, @now, @created_by, @now, @now),
(@master_id, 'OCP', 8, 1, @now, @created_by, @now, @now),
(@master_id, 'Sterilization', 9, 1, @now, @created_by, @now, @now);

-- 14. Chronic infection
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Chronic infection', 'SINGLE_SELECT', 1, 14, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Pos', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Neg', 2, 1, @now, @created_by, @now, @now);

-- 15. Renal Disease
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Renal Disease', 'SINGLE_SELECT', 1, 15, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 16. Auto-immune and connective tissue disorder
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Auto-immune and connective tissue disorder', 'SINGLE_SELECT', 1, 16, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 17. Haematological disorder
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Haematological disorder', 'SINGLE_SELECT', 1, 17, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 18. Others
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@facility_id, @category, 'Others', 'FREE_TEXT', 1, 18, 1, @now, @created_by, @now, @now);


-- ==============================================================================
-- PART 2: FAMILY HISTORY
-- ==============================================================================
SET @category = 'FAMILY_HISTORY';

-- 1. Diabetes
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Diabetes', 'MULTI_SELECT', 1, 1, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Father', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Mother', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'Siblings', 3, 1, @now, @created_by, @now, @now),
(@master_id, 'Others', 4, 1, @now, @created_by, @now, @now);

-- 2. Hypertension
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Hypertension', 'MULTI_SELECT', 1, 2, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Father', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Mother', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'Siblings', 3, 1, @now, @created_by, @now, @now),
(@master_id, 'Others', 4, 1, @now, @created_by, @now, @now);

-- 3. Thyroid
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Thyroid', 'MULTI_SELECT', 1, 3, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Father', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Mother', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'Siblings', 3, 1, @now, @created_by, @now, @now),
(@master_id, 'Others', 4, 1, @now, @created_by, @now, @now);

-- 4. Thromboembolism
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Thromboembolism', 'MULTI_SELECT', 1, 4, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Father', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Mother', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'Siblings', 3, 1, @now, @created_by, @now, @now),
(@master_id, 'Others', 4, 1, @now, @created_by, @now, @now);

-- 5. Psychiatric problems
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Psychiatric problems', 'MULTI_SELECT', 1, 5, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Anxiety', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Depression', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'Schizophrenia', 3, 1, @now, @created_by, @now, @now),
(@master_id, 'Bipolar', 4, 1, @now, @created_by, @now, @now),
(@master_id, 'PND', 5, 1, @now, @created_by, @now, @now);

-- 6. Stroke
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Stroke', 'SINGLE_SELECT', 1, 6, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 7. Cancers
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Cancers', 'SINGLE_SELECT', 1, 7, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 8. Epilepsy
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Epilepsy', 'SINGLE_SELECT', 1, 8, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 9. Bleeding Disorders
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Bleeding Disorders', 'SINGLE_SELECT', 1, 9, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 10. TB
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'TB', 'SINGLE_SELECT', 1, 10, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 11. Twins
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Twins', 'SINGLE_SELECT', 1, 11, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 12. Mentally Challenged
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Mentally Challenged', 'SINGLE_SELECT', 1, 12, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 13. Physically Challenged
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Physically Challenged', 'SINGLE_SELECT', 1, 13, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 14. Thalassemia/Hemoglobinopathy
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Thalassemia/Hemoglobinopathy', 'SINGLE_SELECT', 1, 14, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 15. Others
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@facility_id, @category, 'Others', 'FREE_TEXT', 1, 15, 1, @now, @created_by, @now, @now);


-- ==============================================================================
-- PART 3: SURGICAL HISTORY
-- ==============================================================================
SET @category = 'SURGICAL_HISTORY';

-- 1. CS (Cesarean Section)
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'CS (Cesarean Section)', 'SINGLE_SELECT', 1, 1, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Prev 1 CS', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'Prev 2 CS', 3, 1, @now, @created_by, @now, @now),
(@master_id, 'Others', 4, 1, @now, @created_by, @now, @now);

-- 2. D&C (Dilation & Curettage)
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'D&C (Dilation & Curettage)', 'SINGLE_SELECT', 1, 2, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 3. Myomectomy
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Myomectomy', 'SINGLE_SELECT', 1, 3, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Abdominal', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'laproscopic', 3, 1, @now, @created_by, @now, @now);

-- 4. Ovarian Cystectomy
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Ovarian Cystectomy', 'SINGLE_SELECT', 1, 4, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Abdominal', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'laproscopic', 3, 1, @now, @created_by, @now, @now);

-- 5. Tubectomy
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Tubectomy', 'SINGLE_SELECT', 1, 5, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Abdominal', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'laproscopic', 3, 1, @now, @created_by, @now, @now);

-- 6. Laparoscopy
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Laparoscopy', 'SINGLE_SELECT', 1, 6, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 7. Hysteroscopy
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Hysteroscopy', 'SINGLE_SELECT', 1, 7, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 8. Appendectomy
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Appendectomy', 'SINGLE_SELECT', 1, 8, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Abdominal', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'laproscopic', 3, 1, @now, @created_by, @now, @now);

-- 9. Cholecystectomy
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Cholecystectomy', 'SINGLE_SELECT', 1, 9, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`) VALUES
(@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now),
(@master_id, 'Abdominal', 2, 1, @now, @created_by, @now, @now),
(@master_id, 'laproscopic', 3, 1, @now, @created_by, @now, @now);

-- 10. Hysterotomy
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Hysterotomy', 'SINGLE_SELECT', 1, 10, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 11. Metroplasty/Septal resection
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Metroplasty/Septal resection', 'SINGLE_SELECT', 1, 11, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 12. Cardiac
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@facility_id, @category, 'Cardiac', 'FREE_TEXT', 1, 12, 1, @now, @created_by, @now, @now);

-- 13. Spine
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@facility_id, @category, 'Spine', 'FREE_TEXT', 1, 13, 1, @now, @created_by, @now, @now);

-- 14. Neuro
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@facility_id, @category, 'Neuro', 'FREE_TEXT', 1, 14, 1, @now, @created_by, @now, @now);

-- 15. Others
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@facility_id, @category, 'Others', 'FREE_TEXT', 1, 15, 1, @now, @created_by, @now, @now);


-- ==============================================================================
-- PART 4: DRUG ALLERGIES
-- ==============================================================================
SET @category = 'DRUG_ALLERGIES';

-- 1. Penicillin
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Penicillin', 'SINGLE_SELECT', 1, 1, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 2. Cephalosporins
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Cephalosporins', 'SINGLE_SELECT', 1, 2, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 3. Sulfa Drugs
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Sulfa Drugs', 'SINGLE_SELECT', 1, 3, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 4. NSAIDS
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'NSAIDS', 'SINGLE_SELECT', 1, 4, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 5. Lidocaine
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Lidocaine', 'SINGLE_SELECT', 1, 5, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 6. Iron preparations
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Iron preparations', 'SINGLE_SELECT', 1, 6, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 7. Morphine
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Morphine', 'SINGLE_SELECT', 1, 7, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 8. Latex
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Latex', 'SINGLE_SELECT', 1, 8, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 9. Iodine
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Iodine', 'SINGLE_SELECT', 1, 9, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 10. Others
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@facility_id, @category, 'Others', 'FREE_TEXT', 1, 10, 1, @now, @created_by, @now, @now);


-- ==============================================================================
-- PART 5: PERSONAL HISTORY
-- ==============================================================================
SET @category = 'PERSONAL_HISTORY';

-- 1. Smoking
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Smoking', 'SINGLE_SELECT', 1, 1, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 2. Alcohol
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Alcohol', 'SINGLE_SELECT', 1, 2, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 3. Substance Abuse
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Substance Abuse', 'SINGLE_SELECT', 1, 3, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 4. Consanguinity
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Consanguinity', 'SINGLE_SELECT', 1, 4, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 5. Single Mother
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Single Mother', 'SINGLE_SELECT', 1, 5, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 6. Psychological stress
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Psychological stress', 'SINGLE_SELECT', 1, 6, 1, @now, @created_by, @now, @now, 'No', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Yes', 1, 1, @now, @created_by, @now, @now);

-- 7. Micturition Normal
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Micturition', 'SINGLE_SELECT', 1, 7, 1, @now, @created_by, @now, @now, 'Normal', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Abnormal', 1, 1, @now, @created_by, @now, @now);

-- 8. Bowels Normal
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`, `mdhm_no_option_label`, `mdhm_no_option_position`)
VALUES (@facility_id, @category, 'Bowels', 'SINGLE_SELECT', 1, 8, 1, @now, @created_by, @now, @now, 'Normal', 'TOP');
SET @master_id = LAST_INSERT_ID();
INSERT INTO `med_history_master_option` (`med_history_master_id`, `mhmo_name`, `mhmo_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@master_id, 'Abnormal', 1, 1, @now, @created_by, @now, @now);

-- 9. Others
INSERT INTO `med_history_master` (`facility_id`, `mdhm_category`, `mdhm_name`, `mdhm_input_type`, `mdhm_display_default`, `mdhm_display_order`, `is_active`, `activated_at`, `created_by`, `created_at`, `updated_at`)
VALUES (@facility_id, @category, 'Others', 'FREE_TEXT', 1, 9, 1, @now, @created_by, @now, @now);