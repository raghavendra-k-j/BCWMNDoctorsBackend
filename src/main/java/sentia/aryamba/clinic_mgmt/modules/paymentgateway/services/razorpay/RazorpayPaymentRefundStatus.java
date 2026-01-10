package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents the refund status of a payment.
 */
public enum RazorpayPaymentRefundStatus {

    /** Part of the payment amount has been refunded. */
    @JsonProperty("partial")
    PARTIAL,

    /** The entire payment amount has been refunded. */
    @JsonProperty("full")
    FULL
}
