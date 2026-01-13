package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO representing a Razorpay Payment.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RazorpayPayment {

    private String id;

    @JsonProperty("order_id")
    private String orderId;

    private Integer amount;

    private RazorpayPaymentStatus status;

    private String method;

    @JsonProperty("amount_refunded")
    private Integer amountRefunded;

    @JsonProperty("refund_status")
    private RazorpayPaymentRefundStatus refundStatus;

    private Integer fee;
}

