package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Razorpay-specific webhook event types.
 * Code Review: COMPLETED
 */
@Getter
@AllArgsConstructor
public enum RazorpayEventType {

    /**
     * Triggered when a payment is authorised.
     */
    PAYMENT_AUTHORIZED("payment.authorized"),

    /**
     * Triggered when a payment is successfully captured.
     */
    PAYMENT_CAPTURED("payment.captured"),

    /**
     * Triggered when a payment fails.
     */
    PAYMENT_FAILED("payment.failed");

    private final String value;

    private static final Map<String, RazorpayEventType> VALUES_MAP = Arrays.stream(values()).collect(Collectors.toMap(RazorpayEventType::getValue, Function.identity()));

    public static RazorpayEventType fromValue(String value) {
        if (value == null) {
            return null;
        }
        return VALUES_MAP.get(value);
    }

    public static RazorpayEventType requireFromValue(String value) {
        RazorpayEventType eventType = fromValue(value);
        if (eventType == null) {
            throw new IllegalArgumentException("Unknown RazorpayEventType value: " + value);
        }
        return eventType;
    }
}
