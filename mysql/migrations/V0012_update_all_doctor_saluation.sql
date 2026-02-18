-- 1. Disable safe update mode for this session
SET SQL_SAFE_UPDATES = 0;

-- 2. Perform the update
UPDATE facility_staff fs
JOIN staff_role sr ON fs.staff_role_id = sr.staff_role_id
SET fs.fstf_salutation = 'Dr.'
WHERE sr.srol_type = 'doctor';

-- 3. Re-enable safe update mode (Recommended best practice)
SET SQL_SAFE_UPDATES = 1;