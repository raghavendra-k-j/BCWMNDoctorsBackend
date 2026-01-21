package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGEventType;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgWebhookEvent;

/**
 * Mapper for converting Razorpay webhook JSON payloads to domain models.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class RazorpayWebhookDTOMapper {

    /**
     * Constants used for logging to find context in case of errors.
     */
    private static final String CONTEXT_WEBHOOK_EVENT = "RazorpayWebhookEvent";
    private static final String CONTEXT_PAYMENT = "RazorpayPayment";


    private final ObjectMapper objectMapper;
    private final RazorpayJsonHelper jsonHelper;
    private final RazorpayDtoHelper razorpayDtoHelper;


    //#region Webhook JSON Parsing

    /**
     * Parses raw JSON payload to RazorpayWebhookEvent.
     * Supports only events defined in {@link RazorpayEventType}.
     * Code Review: COMPLETED
     */
    public RazorpayWebhookEvent parseWebhookEvent(@NotBlank String jsonPayload) {
        try {
            JsonNode root = objectMapper.readTree(jsonPayload);

            RazorpayWebhookEvent event = new RazorpayWebhookEvent();

            String eventTypeStr = jsonHelper.getString(root, "event", CONTEXT_WEBHOOK_EVENT);
            event.setEventType(RazorpayEventType.requireFromValue(eventTypeStr));

            // Parse contains array
            event.setContains(jsonHelper.getStringListOrEmpty(root, "contains"));

            // Store payload for later extraction
            event.setPayload(root.get("payload"));
            return event;
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid webhook JSON payload format", e);
        }
    }

    /**
     * Extracts RazorpayPayment from webhook event payload from payment related events.
     * Code Review: COMPLETED
     */
    public RazorpayPayment extractPaymentFromWebhook(@NotNull RazorpayWebhookEvent event) {
        if (!event.getContains().contains(RazorpayWebhookEvent.KEY_PAYMENT)) {
            return null;
        }
        JsonNode paymentNode = jsonHelper.getNestedNode(event.getPayload(), "payment", "entity");
        if (paymentNode.isMissingNode()) {
            return null;
        }
        return parsePaymentNode(paymentNode);
    }

    /**
     * Parses a payment entity JsonNode into RazorpayPayment DTO.
     * Code Review: COMPLETED
     */
    private RazorpayPayment parsePaymentNode(JsonNode paymentNode) {
        RazorpayPayment payment = new RazorpayPayment();

        // Identifiers
        payment.setId(jsonHelper.getStringNonBlank(paymentNode, "id", CONTEXT_PAYMENT));
        payment.setOrderId(jsonHelper.getStringNonBlank(paymentNode, "order_id", CONTEXT_PAYMENT));

        // Amount, Captured, Status
        payment.setAmount(jsonHelper.getInteger(paymentNode, "amount", CONTEXT_PAYMENT));
        payment.setCaptured(jsonHelper.getBoolean(paymentNode, "captured", CONTEXT_PAYMENT));
        payment.setStatus(RazorpayPaymentStatus.requireFromValue(jsonHelper.getString(paymentNode, "status", CONTEXT_PAYMENT)));

        // Payment Method
        payment.setMethod(jsonHelper.getStringNullable(paymentNode, "method"));

        // Refund Fields
        payment.setAmountRefunded(jsonHelper.getInteger(paymentNode, "amount_refunded", CONTEXT_PAYMENT));
        String refundStatusStr = jsonHelper.getStringNullable(paymentNode, "refund_status");
        if (refundStatusStr != null) {
            payment.setRefundStatus(RazorpayPaymentRefundStatus.fromValue(refundStatusStr));
        }

        // Fee
        payment.setFee(jsonHelper.getIntegerNullable(paymentNode, "fee"));

        return payment;
    }
    //#endregion


    //#region Domain Model Mapping

    /**
     * Converts RazorpayWebhookEvent to domain PgWebhookEvent.
     * Code Review: COMPLETED
     */
    public PgWebhookEvent toPgWebhookEvent(@NotNull RazorpayWebhookEvent rzpEvent) {
        RazorpayPayment rzpPayment = extractPaymentFromWebhook(rzpEvent);
        PgWebhookEvent pgEvent = new PgWebhookEvent();
        pgEvent.setEventType(mapToPGEventType(rzpEvent.getEventType()));
        if (rzpPayment != null) {
            pgEvent.setPayment(razorpayDtoHelper.pgPaymentFromRazorpayPayment(rzpPayment));
        } else {
            pgEvent.setPayment(null);
        }
        return pgEvent;
    }

    /**
     * Maps RazorpayEventType to domain PGEventType.
     * Code Review: COMPLETED
     */
    public PGEventType mapToPGEventType(RazorpayEventType rzpEventType) {
        if (rzpEventType == null) {
            return null;
        }
        return switch (rzpEventType) {
            case PAYMENT_AUTHORIZED -> PGEventType.PAYMENT_AUTHORIZED;
            case PAYMENT_CAPTURED -> PGEventType.PAYMENT_CAPTURED;
            case PAYMENT_FAILED -> PGEventType.PAYMENT_FAILED;
        };
    }
    //#endregion
}
