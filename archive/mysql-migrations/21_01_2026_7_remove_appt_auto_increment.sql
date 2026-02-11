-- Remove AUTO_INCREMENT from appointment table
ALTER TABLE appointment MODIFY appointment_id BIGINT NOT NULL;

-- Remove AUTO_INCREMENT from appointment_payment table
ALTER TABLE appointment_payment MODIFY appointment_payment_id BIGINT NOT NULL;
