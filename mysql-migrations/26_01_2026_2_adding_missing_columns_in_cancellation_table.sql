ALTER TABLE appointment_cancellation
ADD COLUMN apcl_calculated_refund_amount DECIMAL(10,2) DEFAULT NULL AFTER apcl_refund_percentage;

ALTER TABLE appointment_cancellation 
MODIFY COLUMN apcl_refund_status varchar(30) NULL;