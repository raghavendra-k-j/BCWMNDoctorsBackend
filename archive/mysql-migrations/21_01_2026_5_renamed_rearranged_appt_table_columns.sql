ALTER TABLE `appointment` 
CHANGE COLUMN `apts_payment_id` `appointment_payment_id` BIGINT NULL DEFAULT NULL AFTER `doctor_timeslots_id`,
CHANGE COLUMN `facility_id` `facility_id` BIGINT NOT NULL ,
CHANGE COLUMN `patient_id` `patient_id` VARCHAR(50) NOT NULL ,
CHANGE COLUMN `doctor_id` `doctor_id` BIGINT NOT NULL ,
CHANGE COLUMN `doctor_timeslots_id` `doctor_timeslots_id` BIGINT NOT NULL ;
