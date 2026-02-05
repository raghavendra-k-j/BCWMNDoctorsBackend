ALTER TABLE facility_staff ADD COLUMN fstf_salutation VARCHAR(10) NULL AFTER fstf_user_name;

SET SQL_SAFE_UPDATES = 0;

UPDATE facility_staff fs 
JOIN staff_role sr ON fs.staff_role_id = sr.staff_role_id
SET fs.fstf_salutation = 'Dr.'
WHERE sr.srol_type = 'doctor';

SET SQL_SAFE_UPDATES = 1;
