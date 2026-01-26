package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * DTO for Razorpay webhook event payload.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RazorpayWebhookEvent {

    public static final String KEY_PAYMENT = "payment";
    private RazorpayEventType eventType;
    private List<String> contains;
    private JsonNode payload;
}
