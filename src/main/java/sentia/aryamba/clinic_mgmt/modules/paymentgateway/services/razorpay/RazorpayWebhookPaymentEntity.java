package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Wrapper for payment entity inside webhook payload.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RazorpayWebhookPaymentEntity {
    private RazorpayPayment entity;
}
