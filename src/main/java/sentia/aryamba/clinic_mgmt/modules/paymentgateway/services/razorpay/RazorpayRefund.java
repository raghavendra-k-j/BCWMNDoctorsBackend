package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO representing a Razorpay Refund.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RazorpayRefund {
    private String id;
    private Integer amount;
    private String paymentId;
    private RazorpayRefundStatus status;
}
