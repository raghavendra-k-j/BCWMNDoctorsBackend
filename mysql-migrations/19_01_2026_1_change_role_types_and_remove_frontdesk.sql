-- ---------------------------------------------------------
-- MIGRATION SCRIPT: REMOVE FRONT_DESK & UPGRADE TO ADMIN
-- ---------------------------------------------------------

-- 1. Disable Safe Update Mode to allow updates/deletes based on non-PK columns
SET SQL_SAFE_UPDATES = 0;

-- 2. Update existing 'Front Desk' staff to 'Admin'
--    This finds the IDs dynamically to ensure safety across environments.
UPDATE facility_staff 
SET staff_role_id = (
    SELECT staff_role_id 
    FROM staff_role 
    WHERE srol_type = 'admin' 
    LIMIT 1
) 
WHERE staff_role_id = (
    SELECT staff_role_id 
    FROM staff_role 
    WHERE srol_type = 'front_desk' 
    LIMIT 1
);

-- 3. Delete the 'Front Desk' role definition from staff_role
--    (Note: If FK constraints are set to CASCADE, this might clean 
--    staff_role_permission automatically, but step 4 ensures it).
DELETE FROM staff_role 
WHERE srol_type = 'front_desk';

-- 4. Clean up orphan records in staff_role_permission
--    Removes links to role IDs that no longer exist in staff_role.
DELETE srp 
FROM staff_role_permission srp 
LEFT JOIN staff_role sr ON srp.staff_role_id = sr.staff_role_id 
WHERE sr.staff_role_id IS NULL;

-- 5. Clean up records in role_type_permission
--    Removes permissions specifically assigned to the string 'front_desk'.
DELETE FROM role_type_permission 
WHERE srtp_role_type = 'front_desk';

-- 6. Re-enable Safe Update Mode
SET SQL_SAFE_UPDATES = 1;

-- ---------------------------------------------------------
-- MIGRATION COMPLETE
-- ---------------------------------------------------------