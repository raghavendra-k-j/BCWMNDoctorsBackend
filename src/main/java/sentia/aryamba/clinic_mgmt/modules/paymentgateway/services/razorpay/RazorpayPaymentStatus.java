package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents the various lifecycle states of a Razorpay Payment.
 */
public enum RazorpayPaymentStatus {

    /** The first state. Payment details provided but not processed. */
    @JsonProperty("created")
    CREATED,

    /** Bank successfully authenticated payment. Money deducted but not settled. */
    @JsonProperty("authorized")
    AUTHORIZED,

    /** Payment verified as complete by Razorpay. Amount settled to account. */
    @JsonProperty("captured")
    CAPTURED,

    /** Successfully captured payment has been refunded. */
    @JsonProperty("refunded")
    REFUNDED,

    /** Unsuccessful payment attempt. Auto-refund in 5-7 days. */
    @JsonProperty("failed")
    FAILED
}
