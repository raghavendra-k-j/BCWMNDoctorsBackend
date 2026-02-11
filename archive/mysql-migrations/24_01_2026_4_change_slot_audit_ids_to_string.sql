-- Change created_by and updated_by columns to VARCHAR in doctor_timeslots table

ALTER TABLE doctor_timeslots MODIFY created_by VARCHAR(50);
ALTER TABLE doctor_timeslots MODIFY updated_by VARCHAR(50);
