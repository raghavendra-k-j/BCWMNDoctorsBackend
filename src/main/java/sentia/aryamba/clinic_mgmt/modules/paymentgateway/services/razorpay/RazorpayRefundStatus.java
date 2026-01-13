package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Represents the lifecycle states of a Razorpay Refund.
 * Belongs to {@link RazorpayRefund}.
 */
@Getter
public enum RazorpayRefundStatus {

    /**
     * This state indicates that Razorpay is attempting to process the refund.
     */
    PENDING("pending"),

    /**
     * This is the final state of the refund.
     */
    PROCESSED("processed"),

    /**
     * A refund can attain the failed state in the following scenarios:
     * - Normal refund is not possible for a payment which is more than 6 months old.
     * - Instant Refund can sometimes fail because of customer's account or bank-related issues.
     */
    FAILED("failed");

    private final String value;

    RazorpayRefundStatus(String value) {
        this.value = value;
    }

    private static final Map<String, RazorpayRefundStatus> VALUES_MAP = Arrays.stream(values()).collect(Collectors.toMap(RazorpayRefundStatus::getValue, Function.identity()));

    public static RazorpayRefundStatus fromValue(String value) {
        if (value == null) {
            return null;
        }
        return VALUES_MAP.get(value);
    }

    public static RazorpayRefundStatus requireFromValue(String value) {
        RazorpayRefundStatus status = fromValue(value);
        if (status == null) {
            throw new IllegalArgumentException("Unknown RazorpayRefundStatus value: " + value);
        }
        return status;
    }
}