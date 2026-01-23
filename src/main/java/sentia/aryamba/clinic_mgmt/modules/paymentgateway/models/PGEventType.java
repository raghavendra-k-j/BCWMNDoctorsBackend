package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

/**
 * Represents payment gateway webhook event types.
 * Code Review: COMPLETED
 */
public enum PGEventType {
    /**
     * Payment has been authorized by the bank but not yet captured.
     */
    PAYMENT_AUTHORIZED,

    /**
     * Payment has been successfully captured.
     */
    PAYMENT_CAPTURED,

    /**
     * Payment has failed.
     */
    PAYMENT_FAILED
}
