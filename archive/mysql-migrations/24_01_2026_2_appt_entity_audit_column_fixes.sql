-- Change created_by and updated_by columns to VARCHAR in appointment and appointment_payment tables

ALTER TABLE appointment MODIFY created_by VARCHAR(50);
ALTER TABLE appointment MODIFY updated_by VARCHAR(50);

ALTER TABLE appointment_payment MODIFY created_by VARCHAR(50);
ALTER TABLE appointment_payment MODIFY updated_by VARCHAR(50);
