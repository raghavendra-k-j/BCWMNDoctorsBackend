-- ================================================
-- patient table: trim trailing dot from pati_salutation
-- ================================================
UPDATE patient
SET pati_salutation = TRIM(TRAILING '.' FROM pati_salutation)
WHERE pati_salutation LIKE '%.';

-- ================================================
-- facility_staff table: trim trailing dot from fstf_salutation
-- ================================================
UPDATE facility_staff
SET fstf_salutation = TRIM(TRAILING '.' FROM fstf_salutation)
WHERE fstf_salutation LIKE '%.';