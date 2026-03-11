package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO representing a Razorpay Payment.
 * <a href="https://razorpay.com/docs/api/payments/entity/?preferred-country=IN">View Details</a>
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RazorpayPayment {

    private String id;
    private String orderId;

    private Integer amount;
    private boolean captured;
    private RazorpayPaymentStatus status;

    private String method;

    private Integer amountRefunded;
    private RazorpayPaymentRefundStatus refundStatus;


    private Integer fee;

    /**
     * Unix timestamp when the payment was created at Razorpay.
     */
    private Long createdAt;
}
