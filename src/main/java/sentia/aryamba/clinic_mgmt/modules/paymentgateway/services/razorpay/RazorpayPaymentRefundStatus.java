package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Represents the refund status of {@link RazorpayPayment}.
 * Code Review: COMPLETED
 */
@Getter
public enum RazorpayPaymentRefundStatus {

    /**
     * Part of the payment amount has been refunded.
     */
    PARTIAL("partial"),

    /**
     * The entire payment amount has been refunded.
     */
    FULL("full");

    private final String value;

    RazorpayPaymentRefundStatus(String value) {
        this.value = value;
    }

    private static final Map<String, RazorpayPaymentRefundStatus> VALUES_MAP = Arrays.stream(values()).collect(Collectors.toMap(RazorpayPaymentRefundStatus::getValue, Function.identity()));

    public static RazorpayPaymentRefundStatus fromValue(String value) {
        if (value == null) {
            return null;
        }
        return VALUES_MAP.get(value);
    }

    public static RazorpayPaymentRefundStatus requireFromValue(String value) {
        RazorpayPaymentRefundStatus status = fromValue(value);
        if (status == null) {
            throw new IllegalArgumentException("Unknown RazorpayPaymentRefundStatus value: " + value);
        }
        return status;
    }
}