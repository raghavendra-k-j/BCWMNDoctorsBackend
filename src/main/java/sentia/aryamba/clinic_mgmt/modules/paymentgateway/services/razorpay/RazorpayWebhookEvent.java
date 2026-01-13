package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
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

    private String entity;

    private String event;

    private List<String> contains;

    private JsonNode payload;

    @JsonProperty("created_at")
    private Long createdAt;

    /**
     * Returns the parsed event type enum.
     */
    public RazorpayEventType getEventType() {
        return RazorpayEventType.fromValue(event);
    }

    /**
     * Checks if payload contains a payment entity.
     */
    public boolean containsPayment() {
        return contains != null && contains.contains("payment");
    }
}
