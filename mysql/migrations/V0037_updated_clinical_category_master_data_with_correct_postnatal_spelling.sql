UPDATE clinical_category_master
SET cctm_name = 'Postnatal'
WHERE cctm_name = 'Post-natal';

UPDATE appointment_type_master
SET atym_apt_type_name = 'Reports Review'
WHERE appointment_type_master_id = 3;