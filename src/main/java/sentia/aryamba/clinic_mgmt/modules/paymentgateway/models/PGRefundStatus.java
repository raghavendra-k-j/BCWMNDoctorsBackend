package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

/**
 * Represents the lifecycle states of {@link PGRefundStatus}
 * Code Review: COMPLETED
 */
public enum PGRefundStatus {
    /**
     * Payment gateway refund is initiated but not yet completed.
     */
    PENDING,

    /**
     * Refund completed successfully.
     */
    PROCESSED,

    /**
     * Refund failed.
     */
    FAILED
}
