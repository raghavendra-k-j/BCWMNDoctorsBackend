package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

/**
 * Represents the lifecycle states of a Payment Gateway Refund.
 */
public enum PGRefundStatus {
    /** Razorpay is processing the refund. */
    PENDING,

    /** Refund completed successfully. */
    PROCESSED,

    /** Refund failed. */
    FAILED
}
