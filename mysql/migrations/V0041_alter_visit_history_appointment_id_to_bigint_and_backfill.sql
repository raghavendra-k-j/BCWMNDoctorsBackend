ALTER TABLE visit_history
    MODIFY COLUMN appointment_id BIGINT NULL COMMENT 'Linked appointment id for ANC/PNC visit records.';

UPDATE visit_history vh
INNER JOIN appointment_visit av
    ON av.patient_id = vh.patient_id
   AND av.visit_id = vh.vhis_visit_id
   AND av.visit_internal_category = 'OBSTETRICS'
SET vh.appointment_id = av.appointment_id
WHERE vh.appointment_id IS NULL;
