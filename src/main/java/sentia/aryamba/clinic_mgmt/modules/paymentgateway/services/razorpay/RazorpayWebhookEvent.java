package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for Razorpay webhook event payload.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RazorpayWebhookEvent {

    //#region Constants
    public static final String CONTAINS_PAYMENT = "payment";
    public static final String CONTAINS_ORDER = "order";
    public static final String CONTAINS_REFUND = "refund";
    //#endregion

    private String entity;

    private RazorpayEventType eventType;

    private List<String> contains;

    private JsonNode payload;

    /**
     * Checks if payload contains a payment entity.
     */
    public boolean containsPayment() {
        return contains != null && contains.contains(CONTAINS_PAYMENT);
    }
}
