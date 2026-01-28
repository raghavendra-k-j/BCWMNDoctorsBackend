ALTER TABLE appointment_cancellation
ADD COLUMN apcl_pg_refund_id BIGINT DEFAULT NULL,
ADD COLUMN apcl_refunded_at DATETIME DEFAULT NULL;
