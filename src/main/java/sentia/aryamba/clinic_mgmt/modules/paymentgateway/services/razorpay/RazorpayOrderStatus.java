package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents the specific lifecycle states of a Razorpay Order.
 */
public enum RazorpayOrderStatus {

    /** Initial state when the order is created. */
    @JsonProperty("created")
    CREATED,

    /** State when a payment has been attempted for the order but not yet captured. */
    @JsonProperty("attempted")
    ATTEMPTED,

    /** Final state when payment has been successfully authorized and captured. */
    @JsonProperty("paid")
    PAID
}
