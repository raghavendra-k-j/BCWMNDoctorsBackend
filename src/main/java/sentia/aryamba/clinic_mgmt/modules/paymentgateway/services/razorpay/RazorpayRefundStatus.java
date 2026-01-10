package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents the lifecycle states of a Razorpay Refund.
 * https://razorpay.com/docs/api/refunds/entity
 */
public enum RazorpayRefundStatus {

    /**
     * This state indicates that Razorpay is attempting to process the refund.
     */
    @JsonProperty("pending")
    PENDING,

    /**
     * This is the final state of the refund.
     */
    @JsonProperty("processed")
    PROCESSED,

    /**
     * A refund can attain the failed state in the following scenarios:
     * - Normal refund is not possible for a payment which is more than 6 months old.
     * - Instant Refund can sometimes fail because of customer's account or bank-related issues.
     */
    @JsonProperty("failed")
    FAILED
}
