-- ==============================================================================
-- V0017: Set default values for no-option label on all SINGLE_SELECT and
--        MULTI_SELECT medical history master records.
--
-- Rule:
--   mdhm_no_option_label    = 'No'
--   mdhm_no_option_position = 'TOP'
--
-- Only applies to input types SINGLE_SELECT and MULTI_SELECT.
-- FREE_TEXT records do not display an option list, so they are excluded.
-- ==============================================================================

UPDATE med_history_master
SET
    mdhm_no_option_label    = 'No',
    mdhm_no_option_position = 'TOP'
WHERE
    mdhm_input_type IN ('SINGLE_SELECT', 'MULTI_SELECT');
