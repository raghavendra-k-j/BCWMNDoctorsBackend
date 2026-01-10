package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

/**
 * Represents the refund status of a payment (how much has been refunded).
 */
public enum PGPaymentRefundStatus {
    /** No refund has been issued. */
    NONE,

    /** Part of the payment amount has been refunded. */
    PARTIAL,

    /** The entire payment amount has been refunded. */
    FULL
}
