package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

/**
 * Represents the lifecycle states of {@link PgRefundStatus}
 * Code Review: COMPLETED
 */
public enum PgRefundStatus {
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
