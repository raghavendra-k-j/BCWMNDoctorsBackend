package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Razorpay-specific webhook event types.
 */
@Getter
public enum RazorpayEventType {

    PAYMENT_AUTHORIZED("payment.authorized");

    private final String value;

    RazorpayEventType(String value) {
        this.value = value;
    }

    private static final Map<String, RazorpayEventType> VALUES_MAP =
            Arrays.stream(values())
                    .collect(Collectors.toMap(RazorpayEventType::getValue, Function.identity()));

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
