-- ============================================
-- ALTER SCRIPT: Async Refund System
-- Date: 2025-12-15
-- Description: Create appt_refund table for async refund processing
-- ============================================

-- Create appt_refund table
CREATE TABLE appt_refund (
    refund_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    refund_uid VARCHAR(32) NOT NULL UNIQUE,
    
    -- Appointment & Payment Reference
    appointment_id BIGINT NOT NULL,
    appt_payment_id BIGINT NOT NULL,
    facility_id BIGINT NOT NULL,
    
    -- Refund Details
    refund_amount DECIMAL(12,2) NOT NULL,
    refund_reason VARCHAR(500),
    
    -- Status Tracking
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    pg_refund_id VARCHAR(100),
    pg_status VARCHAR(50),
    pg_response_json TEXT,
    
    -- Processing Metadata
    attempts INT NOT NULL DEFAULT 0,
    next_retry_at DATETIME,
    last_attempted_at DATETIME,
    processed_at DATETIME,
    failed_reason TEXT,
    
    -- Initiated By
    initiated_by_staff_id BIGINT,
    initiated_by_patient_id BIGINT,
    
    -- Audit
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    version INT NOT NULL DEFAULT 0,
    
    -- Indexes for scheduler queries
    INDEX idx_refund_status (status, next_retry_at),
    INDEX idx_refund_appt (appointment_id),
    INDEX idx_refund_facility (facility_id)
);
