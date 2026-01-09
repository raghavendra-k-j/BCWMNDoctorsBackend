package sentia.aryamba.clinic_mgmt.modules.pg.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents the lifecycle states of a Razorpay Order.
 * * <ul>
 * <li><b>created:</b> Initial state when order is created. Stays here until payment is attempted.</li>
 * <li><b>attempted:</b> Moves here when a payment is first attempted. Stays here until a payment is captured.</li>
 * <li><b>paid:</b> Moves here after successful capture. No further payments permitted.</li>
 * </ul>
 */
public enum RazorpayOrderStatus {

    @JsonProperty("created")
    CREATED,

    @JsonProperty("attempted")
    ATTEMPTED,

    @JsonProperty("paid")
    PAID;
}