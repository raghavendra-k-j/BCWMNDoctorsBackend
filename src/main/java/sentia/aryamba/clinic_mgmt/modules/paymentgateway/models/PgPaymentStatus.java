package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

/**
 * Represents the lifecycle states of a Payment Gateway Payment.
 * Code Review: COMPLETED
 */
public enum PgPaymentStatus {
    /**
     * Initial state when payment is created but not yet authorized.
     */
    PENDING,

    /**
     * Payment has been authorized, but not yet captured.
     */
    AUTHORIZED,

    /**
     * Payment verified and captured; amount will be settled.
     */
    CAPTURED,

    /**
     * Payment has been fully refunded to the customer.
     */
    REFUNDED,

    /**
     * Payment attempt failed.
     */
    FAILED
}
