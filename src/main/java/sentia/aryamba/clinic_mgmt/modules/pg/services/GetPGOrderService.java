package sentia.aryamba.clinic_mgmt.modules.pg.services;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.modules.pg.exceptions.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.pg.models.PGOrderDetails;

import java.util.HashMap;
import java.util.Map;

/**
 * Service responsible for fetching payment order details via Razorpay.
 * <p>
 * This service wraps the Razorpay SDK to retrieve order information,
 * which is useful for tracking payment status and order lifecycle.
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class GetPGOrderService {

    private final RazorpayClientFactory razorpayClientFactory;

    /**
     * Fetches the details of a specific order from the payment gateway.
     *
     * @param facilityId The facility ID associated with the order.
     * @param orderId The unique identifier of the order (e.g., order_DaaS6LOUAASb7Y).
     * @return PGOrderDetails containing the order information.
     * @throws IllegalArgumentException  if orderId is blank
     * @throws PaymentGatewayException   if the order fetch fails
     */
    public PGOrderDetails fetchOrderDetails(Long facilityId, @NotBlank String orderId) {
        // Validate order ID
        validateOrderId(orderId);

        try {
            log.debug("Fetching order details for orderId: {}", orderId);

            // Get facility-specific client
            RazorpayClient razorpayClient = razorpayClientFactory.createClient(facilityId);

            // Fetch order via Razorpay SDK
            Order order = razorpayClient.orders.fetch(orderId);

            // Map and return response
            PGOrderDetails details = mapOrderToDetails(order);
            log.debug("Successfully fetched order details: {}", details.getId());
            return details;

        } catch (RazorpayException rpe) {
            log.error("Razorpay fetch order failed for orderId: {}", orderId, rpe);
            PaymentGatewayException ex = new PaymentGatewayException(
                    "Razorpay fetch order failed",
                    "Payment processing error",
                    "Unable to fetch payment order details. Please try again."
            );
            ex.setCause(rpe);
            ex.setSeverity(Severity.CRITICAL);
            throw ex;
        } catch (PaymentGatewayException pge) {
            // Re-throw PaymentGatewayException as-is to avoid double wrapping
            throw pge;
        } catch (Exception e) {
            log.error("Unexpected error while fetching PG order for orderId: {}", orderId, e);
            PaymentGatewayException ex = new PaymentGatewayException(
                    "Unexpected error during fetch order",
                    "Payment processing error",
                    "Unable to fetch payment order details. Please try again."
            );
            ex.setCause(e);
            ex.setSeverity(Severity.CRITICAL);
            throw ex;
        }
    }

    /**
     * Validates the order ID format.
     *
     * @param orderId The order ID to validate.
     * @throws IllegalArgumentException if orderId is blank or invalid format.
     */
    private void validateOrderId(String orderId) {
        if (!StringUtils.hasText(orderId)) {
            throw new IllegalArgumentException("Order ID must not be blank");
        }
        // Razorpay order IDs typically start with "order_"
        if (!orderId.startsWith("order_")) {
            log.warn("Order ID '{}' does not follow expected format (order_xxx)", orderId);
        }
    }

    /**
     * Maps the Razorpay Order object to our PGOrderDetails model.
     *
     * @param order The Razorpay Order object.
     * @return Mapped PGOrderDetails.
     */
    private PGOrderDetails mapOrderToDetails(Order order) {
        return PGOrderDetails.builder()
                .id(getStringValue(order, "id"))
                .entity(getStringValue(order, "entity"))
                .amount(getLongValue(order, "amount"))
                .amountPaid(getLongValue(order, "amount_paid"))
                .amountDue(getLongValue(order, "amount_due"))
                .currency(getStringValue(order, "currency"))
                .receipt(getStringValue(order, "receipt"))
                .status(getStringValue(order, "status"))
                .attempts(getIntegerValue(order, "attempts"))
                .notes(extractNotes(order))
                .createdAt(getLongValue(order, "created_at"))
                .build();
    }

    /**
     * Safely extracts a String value from the Order object.
     */
    private String getStringValue(Order order, String key) {
        try {
            if (order.has(key)) {
                Object value = order.get(key);
                return value != null ? String.valueOf(value) : null;
            }
        } catch (Exception e) {
            log.warn("Failed to extract string value for key '{}': {}", key, e.getMessage());
        }
        return null;
    }

    /**
     * Safely extracts a Long value from the Order object.
     * Razorpay returns amounts in subunits (e.g., paise for INR).
     */
    private Long getLongValue(Order order, String key) {
        try {
            if (order.has(key)) {
                Object value = order.get(key);
                if (value == null) {
                    return 0L;
                }
                if (value instanceof Number) {
                    return ((Number) value).longValue();
                }
                return Long.parseLong(String.valueOf(value));
            }
        } catch (NumberFormatException e) {
            log.warn("Failed to parse long value for key '{}': {}", key, e.getMessage());
        } catch (Exception e) {
            log.warn("Failed to extract long value for key '{}': {}", key, e.getMessage());
        }
        return 0L;
    }

    /**
     * Safely extracts an Integer value from the Order object.
     */
    private Integer getIntegerValue(Order order, String key) {
        try {
            if (order.has(key)) {
                Object value = order.get(key);
                if (value == null) {
                    return 0;
                }
                if (value instanceof Number) {
                    return ((Number) value).intValue();
                }
                return Integer.parseInt(String.valueOf(value));
            }
        } catch (NumberFormatException e) {
            log.warn("Failed to parse integer value for key '{}': {}", key, e.getMessage());
        } catch (Exception e) {
            log.warn("Failed to extract integer value for key '{}': {}", key, e.getMessage());
        }
        return 0;
    }

    /**
     * Safely extracts notes from the Order object.
     * Notes can be either a JSON object or an empty JSON array.
     */
    private Map<String, Object> extractNotes(Order order) {
        Map<String, Object> notesMap = new HashMap<>();
        try {
            if (order.has("notes")) {
                JSONObject json = order.toJson();
                Object notes = json.get("notes");
                
                // Notes can be a JSONObject or JSONArray (empty array when no notes)
                if (notes instanceof JSONObject notesJson) {
                    for (String key : notesJson.keySet()) {
                        notesMap.put(key, notesJson.get(key));
                    }
                }
                // If it's a JSONArray (empty notes case), we just return empty map
            }
        } catch (Exception e) {
            log.warn("Failed to extract notes from order: {}", e.getMessage());
        }
        return notesMap;
    }
}
