package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Domain model representing a payment gateway webhook event.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PGWebhookEvent {
    private PGEventType eventType;
    private Long createdAt;
    private PGPayment payment;
}
