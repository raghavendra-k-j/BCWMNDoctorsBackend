ALTER TABLE appointment_visit ADD COLUMN patient_id VARCHAR(20) AFTER appointment_id;

UPDATE appointment_visit av
JOIN appointment a ON av.appointment_id = a.appointment_id
SET av.patient_id = a.patient_id;

ALTER TABLE appointment_visit MODIFY COLUMN patient_id VARCHAR(20) NOT NULL;
