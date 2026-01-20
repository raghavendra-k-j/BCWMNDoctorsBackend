package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Dto for Razorpay webhook payload.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RazorpayWebhookPayload {
    private String event;
    private List<String> contains;
    private RazorpayPayment payment;
}
