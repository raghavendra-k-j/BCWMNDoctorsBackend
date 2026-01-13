-- =====================================================
-- Migration: V2026_01_10_01__add_pg_payment_and_refund_ref_ids.sql
-- Purpose: Add payment ID to appointment_payment table and refund reference ID to appointment_refund table
--          Required for production refund processing via Razorpay
-- Date: 2026-01-10
-- =====================================================

-- Add pg_payment_id column to appointment_payment table
-- This stores the Razorpay payment ID (e.g., pay_...) which is required for initiating refunds
ALTER TABLE appointment_payment
    ADD COLUMN pg_payment_id VARCHAR(64) NULL AFTER appy_payment_reference;

-- Add pg_refund_ref_id column to appointment_refund table
-- This stores the Razorpay refund ID (e.g., rfnd_...) returned after refund is created
ALTER TABLE appointment_refund
    ADD COLUMN pg_refund_ref_id VARCHAR(64) NULL AFTER status;

-- Add index for faster lookup by pg_payment_id (optional but recommended)
CREATE INDEX idx_appt_payment_pg_payment_id ON appointment_payment(pg_payment_id);

-- Add index for faster lookup by pg_refund_ref_id (optional but recommended)
CREATE INDEX idx_appt_refund_pg_refund_ref_id ON appointment_refund(pg_refund_ref_id);
