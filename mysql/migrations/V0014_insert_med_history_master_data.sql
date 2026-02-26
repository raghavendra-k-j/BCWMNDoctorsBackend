-- Migration: Insert medical history master data
-- Description: Inserts default master data for medical history categories and options

-- Variables for facility and audit (replace with actual facility_id and user_id when running)
SET @facility_id = 10000;
SET @created_by = NULL;
SET @current_datetime = NOW();

-- ============================================
-- PAST HISTORY
-- ============================================

-- Diabetes (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (1, @facility_id, 'PAST_MEDICAL_HISTORY', 'Diabetes', 'SINGLE_SELECT', TRUE, 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(1, 1, 'Type 1', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(2, 1, 'Type 2', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(3, 1, 'GDM', 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Hypertension (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (2, @facility_id, 'PAST_MEDICAL_HISTORY', 'Hypertension', 'SINGLE_SELECT', TRUE, 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(5, 2, 'Essential', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(6, 2, 'Others', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Thyroid (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (3, @facility_id, 'PAST_MEDICAL_HISTORY', 'Thyroid', 'SINGLE_SELECT', TRUE, 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(8, 3, 'Hypo', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(9, 3, 'Hyper', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(10, 3, 'Others', 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Asthma (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (4, @facility_id, 'PAST_MEDICAL_HISTORY', 'Asthma', 'SINGLE_SELECT', TRUE, 4, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(12, 4, 'Seasonal', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(13, 4, 'Perennial', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(14, 4, 'On Medication', 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Cardiac Problems (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (5, @facility_id, 'PAST_MEDICAL_HISTORY', 'Cardiac Problems', 'SINGLE_SELECT', TRUE, 5, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(16, 5, 'CHD', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(17, 5, 'RHD', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(18, 5, 'PPCM', 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(19, 5, 'Others', 4, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Epilepsy (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (6, @facility_id, 'PAST_MEDICAL_HISTORY', 'Epilepsy', 'SINGLE_SELECT', TRUE, 6, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(21, 6, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- TB (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (7, @facility_id, 'PAST_MEDICAL_HISTORY', 'TB', 'SINGLE_SELECT', TRUE, 7, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(23, 7, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Psychiatric Problems (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (8, @facility_id, 'PAST_MEDICAL_HISTORY', 'Psychiatric Problems', 'SINGLE_SELECT', TRUE, 8, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(25, 8, 'On Going', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(26, 8, 'Past', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(27, 8, 'Others', 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Past Cervical Screening (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (9, @facility_id, 'PAST_MEDICAL_HISTORY', 'Past Cervical Screening', 'SINGLE_SELECT', TRUE, 9, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(29, 9, 'Normal', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(30, 9, 'Abnormal', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Migraine (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (10, @facility_id, 'PAST_MEDICAL_HISTORY', 'Migraine', 'SINGLE_SELECT', TRUE, 10, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(32, 10, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Blood Transfusion (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (11, @facility_id, 'PAST_MEDICAL_HISTORY', 'Blood Transfusion', 'SINGLE_SELECT', TRUE, 11, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(34, 11, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Thromboembolism (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (12, @facility_id, 'PAST_MEDICAL_HISTORY', 'Thromboembolism', 'SINGLE_SELECT', TRUE, 12, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(36, 12, 'PE', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(37, 12, 'DVT', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(38, 12, 'CVT', 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Previous Contraception (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (13, @facility_id, 'PAST_MEDICAL_HISTORY', 'Previous Contraception', 'SINGLE_SELECT', TRUE, 13, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(40, 13, 'Nil', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(41, 13, 'Natural', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(42, 13, 'Barrier', 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(43, 13, 'Cu-T', 4, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(44, 13, 'IUD(Mirena)', 5, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(45, 13, 'Implant', 6, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(46, 13, 'Injectables', 7, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(47, 13, 'OCP', 8, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(48, 13, 'Sterilization', 9, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Chronic Infection (No options specified - Pos/Neg - using as single select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (14, @facility_id, 'PAST_MEDICAL_HISTORY', 'Chronic Infection', 'SINGLE_SELECT', TRUE, 14, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(49, 14, 'Pos', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(50, 14, 'Neg', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Renal Disease (Single Select - No, Yes)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (15, @facility_id, 'PAST_MEDICAL_HISTORY', 'Renal Disease', 'SINGLE_SELECT', TRUE, 15, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(51, 15, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Auto-Immune and Connective Tissue Disorder (Single Select - No, Yes)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (16, @facility_id, 'PAST_MEDICAL_HISTORY', 'Auto-Immune and Connective Tissue Disorder', 'SINGLE_SELECT', TRUE, 16, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(53, 16, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Haematological Disorder (Single Select - No, Yes)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (17, @facility_id, 'PAST_MEDICAL_HISTORY', 'Haematological Disorder', 'SINGLE_SELECT', TRUE, 17, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(55, 17, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Others (Past History) - Free text field, no options
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (18, @facility_id, 'PAST_MEDICAL_HISTORY', 'Others', 'FREE_TEXT', TRUE, 18, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- ============================================
-- FAMILY HISTORY
-- ============================================

-- Diabetes (Multiple Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (19, @facility_id, 'FAMILY_HISTORY', 'Diabetes', 'MULTI_SELECT', TRUE, 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(57, 19, 'Father', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(58, 19, 'Mother', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(59, 19, 'Siblings', 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(60, 19, 'Others', 4, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Hypertension (Multiple Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (20, @facility_id, 'FAMILY_HISTORY', 'Hypertension', 'MULTI_SELECT', TRUE, 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(61, 20, 'Father', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(62, 20, 'Mother', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(63, 20, 'Siblings', 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(64, 20, 'Others', 4, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Thyroid (Multiple Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (21, @facility_id, 'FAMILY_HISTORY', 'Thyroid', 'MULTI_SELECT', TRUE, 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(65, 21, 'Father', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(66, 21, 'Mother', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(67, 21, 'Siblings', 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(68, 21, 'Others', 4, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Thromboembolism (Multiple Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (22, @facility_id, 'FAMILY_HISTORY', 'Thromboembolism', 'MULTI_SELECT', TRUE, 4, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(69, 22, 'Father', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(70, 22, 'Mother', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(71, 22, 'Siblings', 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(72, 22, 'Others', 4, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Psychiatric Problems (Multiple Select - No, Anxiety, Depression, Schizophrenia, Bipolar, PND)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (23, @facility_id, 'FAMILY_HISTORY', 'Psychiatric Problems', 'MULTI_SELECT', TRUE, 5, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(73, 23, 'Anxiety', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(74, 23, 'Depression', 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(75, 23, 'Schizophrenia', 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(76, 23, 'Bipolar', 4, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime),
(77, 23, 'PND', 5, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Stroke (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (24, @facility_id, 'FAMILY_HISTORY', 'Stroke', 'SINGLE_SELECT', TRUE, 6, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(79, 24, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Cancers (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (25, @facility_id, 'FAMILY_HISTORY', 'Cancers', 'SINGLE_SELECT', TRUE, 7, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(81, 25, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Epilepsy (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (26, @facility_id, 'FAMILY_HISTORY', 'Epilepsy', 'SINGLE_SELECT', TRUE, 8, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(83, 26, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Bleeding Disorders (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (27, @facility_id, 'FAMILY_HISTORY', 'Bleeding Disorders', 'SINGLE_SELECT', TRUE, 9, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(85, 27, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- TB (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (28, @facility_id, 'FAMILY_HISTORY', 'TB', 'SINGLE_SELECT', TRUE, 10, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(87, 28, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Twins (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (29, @facility_id, 'FAMILY_HISTORY', 'Twins', 'SINGLE_SELECT', TRUE, 11, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(89, 29, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Mentally Challenged (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (30, @facility_id, 'FAMILY_HISTORY', 'Mentally Challenged', 'SINGLE_SELECT', TRUE, 12, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(91, 30, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Physically Challenged (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (31, @facility_id, 'FAMILY_HISTORY', 'Physically Challenged', 'SINGLE_SELECT', TRUE, 13, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(93, 31, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Thalassemia/Hemoglobinopathy (Single Select - No, Yes)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (32, @facility_id, 'FAMILY_HISTORY', 'Thalassemia/Hemoglobinopathy', 'SINGLE_SELECT', TRUE, 14, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(95, 32, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Others (Family History) - Free text field, no options
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (33, @facility_id, 'FAMILY_HISTORY', 'Others', 'FREE_TEXT', TRUE, 15, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- ============================================
-- PERSONAL HISTORY
-- ============================================

-- Smoking (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (34, @facility_id, 'PERSONAL_HISTORY', 'Smoking', 'SINGLE_SELECT', TRUE, 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(97, 34, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Alcohol (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (35, @facility_id, 'PERSONAL_HISTORY', 'Alcohol', 'SINGLE_SELECT', TRUE, 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(99, 35, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Substance Abuse (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (36, @facility_id, 'PERSONAL_HISTORY', 'Substance Abuse', 'SINGLE_SELECT', TRUE, 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(101, 36, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Consanguinity (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (37, @facility_id, 'PERSONAL_HISTORY', 'Consanguinity', 'SINGLE_SELECT', TRUE, 4, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(103, 37, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Single Mother (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (38, @facility_id, 'PERSONAL_HISTORY', 'Single Mother', 'SINGLE_SELECT', TRUE, 5, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(105, 38, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Psychological Stress (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (39, @facility_id, 'PERSONAL_HISTORY', 'Psychological Stress', 'SINGLE_SELECT', TRUE, 6, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(107, 39, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Micturition Normal (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (40, @facility_id, 'PERSONAL_HISTORY', 'Micturition Normal', 'SINGLE_SELECT', TRUE, 7, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(109, 40, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Bowels Normal (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (41, @facility_id, 'PERSONAL_HISTORY', 'Bowels Normal', 'SINGLE_SELECT', TRUE, 8, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(111, 41, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Others (Personal History) - Free text field, no options
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (42, @facility_id, 'PERSONAL_HISTORY', 'Others', 'FREE_TEXT', TRUE, 9, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- ============================================
-- SURGICAL HISTORY
-- ============================================

-- CS - Cesarean Section (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (43, @facility_id, 'SURGICAL_HISTORY', 'CS - Cesarean Section', 'SINGLE_SELECT', TRUE, 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(113, 43, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- D&C - Dilation & Curettage (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (44, @facility_id, 'SURGICAL_HISTORY', 'D&C - Dilation & Curettage', 'SINGLE_SELECT', TRUE, 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(115, 44, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Myomectomy (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (45, @facility_id, 'SURGICAL_HISTORY', 'Myomectomy', 'SINGLE_SELECT', TRUE, 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(117, 45, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Ovarian Cystectomy (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (46, @facility_id, 'SURGICAL_HISTORY', 'Ovarian Cystectomy', 'SINGLE_SELECT', TRUE, 4, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(119, 46, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Tubectomy (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (47, @facility_id, 'SURGICAL_HISTORY', 'Tubectomy', 'SINGLE_SELECT', TRUE, 5, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(121, 47, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Laparoscopy (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (48, @facility_id, 'SURGICAL_HISTORY', 'Laparoscopy', 'SINGLE_SELECT', TRUE, 6, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(123, 48, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Hysteroscopy (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (49, @facility_id, 'SURGICAL_HISTORY', 'Hysteroscopy', 'SINGLE_SELECT', TRUE, 7, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(125, 49, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Appendectomy (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (50, @facility_id, 'SURGICAL_HISTORY', 'Appendectomy', 'SINGLE_SELECT', TRUE, 8, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(127, 50, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Cholecystectomy (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (51, @facility_id, 'SURGICAL_HISTORY', 'Cholecystectomy', 'SINGLE_SELECT', TRUE, 9, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(129, 51, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Hysterotomy (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (52, @facility_id, 'SURGICAL_HISTORY', 'Hysterotomy', 'SINGLE_SELECT', TRUE, 10, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(131, 52, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Metroplasty/Septal Resection (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (53, @facility_id, 'SURGICAL_HISTORY', 'Metroplasty/Septal Resection', 'SINGLE_SELECT', TRUE, 11, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(133, 53, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Cardiac (Free text field - no options specified)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (54, @facility_id, 'SURGICAL_HISTORY', 'Cardiac', 'FREE_TEXT', TRUE, 12, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Spine (Free text field - no options specified)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (55, @facility_id, 'SURGICAL_HISTORY', 'Spine', 'FREE_TEXT', TRUE, 13, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Neuro (Free text field - no options specified)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (56, @facility_id, 'SURGICAL_HISTORY', 'Neuro', 'FREE_TEXT', TRUE, 14, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Others (Surgical History) - Free text field, no options
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (57, @facility_id, 'SURGICAL_HISTORY', 'Others', 'FREE_TEXT', TRUE, 15, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- ============================================
-- DRUG ALLERGIES
-- ============================================

-- Penicillin (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (58, @facility_id, 'DRUG_ALLERGIES', 'Penicillin', 'SINGLE_SELECT', TRUE, 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(135, 58, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Cephalosporins (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (59, @facility_id, 'DRUG_ALLERGIES', 'Cephalosporins', 'SINGLE_SELECT', TRUE, 2, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(137, 59, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Sulfa Drugs (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (60, @facility_id, 'DRUG_ALLERGIES', 'Sulfa Drugs', 'SINGLE_SELECT', TRUE, 3, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(139, 60, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- NSAIDS (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (61, @facility_id, 'DRUG_ALLERGIES', 'NSAIDS', 'SINGLE_SELECT', TRUE, 4, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(141, 61, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Lidocaine (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (62, @facility_id, 'DRUG_ALLERGIES', 'Lidocaine', 'SINGLE_SELECT', TRUE, 5, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(143, 62, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Iron Preparations (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (63, @facility_id, 'DRUG_ALLERGIES', 'Iron Preparations', 'SINGLE_SELECT', TRUE, 6, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(145, 63, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Morphine (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (64, @facility_id, 'DRUG_ALLERGIES', 'Morphine', 'SINGLE_SELECT', TRUE, 7, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(147, 64, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Latex (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (65, @facility_id, 'DRUG_ALLERGIES', 'Latex', 'SINGLE_SELECT', TRUE, 8, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(149, 65, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Iodine (Single Select)
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (66, @facility_id, 'DRUG_ALLERGIES', 'Iodine', 'SINGLE_SELECT', TRUE, 9, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

INSERT INTO med_history_master_option (med_history_master_option_id, med_history_master_id, mhmo_name, mhmo_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES
(151, 66, 'Yes', 1, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);

-- Others (Drug Allergies) - Free text field, no options
INSERT INTO med_history_master (med_history_master_id, facility_id, mdhm_category, mdhm_name, mdhm_input_type, mdhm_display_default, mdhm_display_order, is_active, activated_at, inactivated_at, inactivated_reason, created_by, created_at, updated_by, updated_at)
VALUES (67, @facility_id, 'DRUG_ALLERGIES', 'Others', 'FREE_TEXT', TRUE, 10, TRUE, @current_datetime, NULL, NULL, @created_by, @current_datetime, @created_by, @current_datetime);
