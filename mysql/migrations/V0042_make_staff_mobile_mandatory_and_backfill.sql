UPDATE facility_staff fs
JOIN (
    SELECT facility_staff_id,
           CAST(6546540000 + ROW_NUMBER() OVER (ORDER BY facility_staff_id) AS CHAR) AS generated_mobile
    FROM facility_staff
    WHERE TRIM(COALESCE(fstf_mobile_no, '')) = ''
) fill ON fill.facility_staff_id = fs.facility_staff_id
SET fs.fstf_mobile_no = fill.generated_mobile;

ALTER TABLE facility_staff
MODIFY COLUMN fstf_mobile_no VARCHAR(15) NOT NULL;
