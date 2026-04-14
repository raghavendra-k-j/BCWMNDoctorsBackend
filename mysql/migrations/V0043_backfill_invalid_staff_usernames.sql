UPDATE facility_staff
SET fstf_user_name = CONCAT('staff_', facility_id, '_', facility_staff_id)
WHERE fstf_user_name IS NULL
   OR TRIM(fstf_user_name) = ''
   OR fstf_user_name NOT REGEXP '^[a-z0-9_]+$';
