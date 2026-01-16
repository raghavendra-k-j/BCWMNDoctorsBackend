package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO representing a Razorpay Payment.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RazorpayPayment {

    private String id;
    private String orderId;

    private Integer amount;
    private RazorpayPaymentStatus status;
    private String method;

    private Integer amountRefunded;
    private RazorpayPaymentRefundStatus refundStatus;

    private Integer fee;
}
