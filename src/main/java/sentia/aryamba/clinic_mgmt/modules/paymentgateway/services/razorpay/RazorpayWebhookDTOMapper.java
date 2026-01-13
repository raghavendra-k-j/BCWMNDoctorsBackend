package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.exceptions.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGEventType;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGWebhookEvent;

/**
 * Mapper for converting Razorpay webhook DTOs to domain models.
 */
@Slf4j
@Component
public class RazorpayWebhookDTOMapper {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RazorpayHelper razorpayHelper;

    public RazorpayWebhookDTOMapper(RazorpayHelper razorpayHelper) {
        this.razorpayHelper = razorpayHelper;
    }


    //#region Webhook Parsing

    /**
     * Deserializes raw JSON payload to RazorpayWebhookEvent.
     */
    public RazorpayWebhookEvent parseWebhookEvent(String jsonPayload) {
        try {
            return objectMapper.readValue(jsonPayload, RazorpayWebhookEvent.class);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse webhook payload", e);
            throw new PaymentGatewayException("Invalid webhook payload format");
        }
    }

    /**
     * Extracts payment from webhook payload (if present).
     */
    public RazorpayPayment extractPaymentFromWebhook(RazorpayWebhookEvent event) {
        if (!event.containsPayment() || event.getPayload() == null) {
            return null;
        }
        try {
            RazorpayWebhookPaymentEntity wrapper = objectMapper.treeToValue(
                    event.getPayload().get("payment"),
                    RazorpayWebhookPaymentEntity.class
            );
            return wrapper != null ? wrapper.getEntity() : null;
        } catch (JsonProcessingException e) {
            log.error("Failed to extract payment from webhook payload", e);
            return null;
        }
    }
    //#endregion


    //#region Domain Mapping

    /**
     * Converts RazorpayWebhookEvent to domain PGWebhookEvent.
     */
    public PGWebhookEvent toPGWebhookEvent(RazorpayWebhookEvent rzpEvent) {
        RazorpayPayment rzpPayment = extractPaymentFromWebhook(rzpEvent);

        return PGWebhookEvent.builder()
                .eventType(mapToPGEventType(rzpEvent.getEventType()))
                .createdAt(rzpEvent.getCreatedAt())
                .payment(rzpPayment != null ? razorpayHelper.toPGPayment(rzpPayment) : null)
                .build();
    }

    /**
     * Maps RazorpayEventType to domain PGEventType.
     */
    public PGEventType mapToPGEventType(RazorpayEventType rzpEventType) {
        if (rzpEventType == null) {
            return null;
        }
        return switch (rzpEventType) {
            case PAYMENT_AUTHORIZED -> PGEventType.PAYMENT_AUTHORIZED;
        };
    }
    //#endregion
}
