
-- Migration to create appointment_refund table for asynchronous refund processing
CREATE TABLE appointment_refund (
    refund_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    refund_uid VARCHAR(32) NOT NULL UNIQUE,

    appointment_id BIGINT NOT NULL,
    appt_payment_id BIGINT NOT NULL,
    facility_id BIGINT NOT NULL,

    refund_amount DECIMAL(12,2) NOT NULL,
    refund_reason VARCHAR(500),

    status VARCHAR(20) NOT NULL,
    pg_refund_id VARCHAR(100),
    pg_status VARCHAR(50),
    pg_response_json TEXT,

    attempts INT NOT NULL,
    next_retry_at DATETIME,
    last_attempted_at DATETIME,
    processed_at DATETIME,
    failed_reason TEXT,

    initiated_by_staff_id BIGINT,
    initiated_by_patient_id BIGINT,

    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    version INT NOT NULL,

    INDEX idx_refund_status (status, next_retry_at),
    INDEX idx_refund_appt (appointment_id),
    INDEX idx_refund_facility (facility_id)
);
