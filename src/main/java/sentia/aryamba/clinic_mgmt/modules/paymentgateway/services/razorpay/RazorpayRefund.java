package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO representing a Razorpay Refund.
 * <a href="https://razorpay.com/docs/api/refunds/entity/">View Details</a>
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RazorpayRefund {
    private String id;
    private String paymentId;
    private String receipt;
    private Integer amount;
    private RazorpayRefundStatus status;
}
