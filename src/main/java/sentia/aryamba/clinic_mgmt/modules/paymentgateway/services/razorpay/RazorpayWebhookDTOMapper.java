package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGEventType;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgWebhookEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapper for converting Razorpay webhook DTOs to domain models.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RazorpayWebhookDTOMapper {

    private final ObjectMapper objectMapper;
    private final RazorpayDtoHelper razorpayDtoHelper;


    //#region Webhook Parsing

    /**
     * Parses raw JSON payload to RazorpayWebhookEvent with manual field mapping.
     */
    public RazorpayWebhookEvent parseWebhookEvent(String jsonPayload) {
        try {
            JsonNode root = objectMapper.readTree(jsonPayload);

            RazorpayWebhookEvent event = new RazorpayWebhookEvent();
            event.setEntity(getStringOrNull(root, "entity"));

            // Parse event type - required field
            String eventTypeStr = requireString(root, "event", "RazorpayWebhookEvent");
            event.setEventType(RazorpayEventType.requireFromValue(eventTypeStr));

            // Parse contains array
            JsonNode containsNode = root.get("contains");
            if (containsNode != null && containsNode.isArray()) {
                List<String> contains = new ArrayList<>();
                for (JsonNode item : containsNode) {
                    contains.add(item.asText());
                }
                event.setContains(contains);
            }

            event.setPayload(root.get("payload"));

            return event;
        } catch (JsonProcessingException e) {
            log.error("Failed to parse webhook payload", e);
            throw new IllegalArgumentException("Invalid webhook JSON payload format", e);
        }
    }

    /**
     * Extracts payment from webhook payload (if present) with manual field mapping.
     */
    public RazorpayPayment extractPaymentFromWebhook(RazorpayWebhookEvent event) {
        if (!event.containsPayment() || event.getPayload() == null) {
            return null;
        }

        JsonNode paymentNode = event.getPayload().path("payment").path("entity");
        if (paymentNode.isMissingNode()) {
            return null;
        }

        RazorpayPayment payment = new RazorpayPayment();

        // Required fields
        payment.setId(requireString(paymentNode, "id", "RazorpayPayment"));
        payment.setOrderId(requireString(paymentNode, "order_id", "RazorpayPayment"));
        payment.setAmount(requireInteger(paymentNode, "amount", "RazorpayPayment"));

        // Parse status - required
        String statusStr = requireString(paymentNode, "status", "RazorpayPayment");
        payment.setStatus(RazorpayPaymentStatus.requireFromValue(statusStr));

        // Optional fields
        payment.setMethod(getStringOrNull(paymentNode, "method"));
        payment.setAmountRefunded(getIntegerOrNull(paymentNode, "amount_refunded"));
        payment.setFee(getIntegerOrNull(paymentNode, "fee"));

        // Parse refund status - optional
        String refundStatusStr = getStringOrNull(paymentNode, "refund_status");
        if (refundStatusStr != null) {
            payment.setRefundStatus(RazorpayPaymentRefundStatus.fromValue(refundStatusStr));
        }

        return payment;
    }
    //#endregion


    //#region Domain Mapping

    /**
     * Converts RazorpayWebhookEvent to domain PgWebhookEvent.
     */
    public PgWebhookEvent toPGWebhookEvent(RazorpayWebhookEvent rzpEvent) {
        RazorpayPayment rzpPayment = extractPaymentFromWebhook(rzpEvent);

        return PgWebhookEvent.builder()
                .eventType(mapToPGEventType(rzpEvent.getEventType()))
                .payment(rzpPayment != null ? razorpayDtoHelper.pgPaymentFromRazorpayPayment(rzpPayment) : null)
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


    //#region JSON Helpers

    /**
     * Gets string value or null if missing.
     */
    private String getStringOrNull(JsonNode node, String field) {
        JsonNode fieldNode = node.get(field);
        return (fieldNode != null && !fieldNode.isNull()) ? fieldNode.asText() : null;
    }

    /**
     * Gets required string value, throws IllegalStateException if missing.
     */
    private String requireString(JsonNode node, String field, String context) {
        String value = getStringOrNull(node, field);
        if (value == null) {
            throw new IllegalStateException(
                    String.format("Required field '%s' is missing in %s", field, context)
            );
        }
        return value;
    }

    /**
     * Gets integer value or null if missing.
     */
    private Integer getIntegerOrNull(JsonNode node, String field) {
        JsonNode fieldNode = node.get(field);
        return (fieldNode != null && !fieldNode.isNull() && fieldNode.isNumber()) ? fieldNode.asInt() : null;
    }

    /**
     * Gets required integer value, throws IllegalStateException if missing.
     */
    private Integer requireInteger(JsonNode node, String field, String context) {
        Integer value = getIntegerOrNull(node, field);
        if (value == null) {
            throw new IllegalStateException(
                    String.format("Required field '%s' is missing in %s", field, context)
            );
        }
        return value;
    }
    //#endregion
}
