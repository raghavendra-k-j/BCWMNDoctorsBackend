package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

/**
 * Represents the lifecycle states of a Payment Gateway Payment.
 */
public enum PGPaymentStatus {
    /** Payment details provided but not yet processed. */
    CREATED,

    /** Bank authenticated payment; money deducted but awaiting capture. */
    AUTHORIZED,

    /** Payment verified and captured; amount will be settled. */
    CAPTURED,

    /** Payment has been fully refunded to the customer. */
    REFUNDED,

    /** Payment attempt failed. */
    FAILED
}
