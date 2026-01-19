package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

/**
 * Represents the lifecycle states of a Payment Gateway Order.
 * Code Review: COMPLETED
 */
public enum PGOrderStatus {
    /**
     * Order has been created and is awaiting payment; payment is not yet completed.
     */
    PENDING,

    /**
     * Payment has been successfully completed.
     */
    PAID
}
