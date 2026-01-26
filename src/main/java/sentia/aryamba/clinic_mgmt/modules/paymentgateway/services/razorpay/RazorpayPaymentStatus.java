package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Represents the various lifecycle states of a Razorpay Payment.
 * Code Review: COMPLETED
 */
@Getter
public enum RazorpayPaymentStatus {

    /**
     * The first state. Payment details provided but not processed.
     */
    CREATED("created"),

    /**
     * Bank authorized the payment. Not yet captured.
     */
    AUTHORIZED("authorized"),

    /**
     * Payment successfully captured.
     */
    CAPTURED("captured"),

    /**
     * Full amount refunded to the customer.
     * If partial refund, status remains {@link #CAPTURED}.
     */
    REFUNDED("refunded"),

    /**
     * Unsuccessful payment attempt.
     * Any amount deducted will be refunded automatically.
     */
    FAILED("failed");


    private final String value;

    RazorpayPaymentStatus(String value) {
        this.value = value;
    }

    private static final Map<String, RazorpayPaymentStatus> VALUES_MAP = Arrays.stream(values()).collect(Collectors.toMap(RazorpayPaymentStatus::getValue, Function.identity()));

    public static RazorpayPaymentStatus fromValue(String value) {
        if (value == null) {
            return null;
        }
        return VALUES_MAP.get(value);
    }

    public static RazorpayPaymentStatus requireFromValue(String value) {
        RazorpayPaymentStatus status = fromValue(value);
        if (status == null) {
            throw new IllegalArgumentException("Unknown RazorpayPaymentStatus value: " + value);
        }
        return status;
    }
}