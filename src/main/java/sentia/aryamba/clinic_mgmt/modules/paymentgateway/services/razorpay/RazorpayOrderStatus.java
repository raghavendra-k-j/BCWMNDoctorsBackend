package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Represents the specific lifecycle states of a Razorpay Order.
 * Code Review: COMPLETED
 */
@Getter
public enum RazorpayOrderStatus {

    /**
     * Initial state when the order is created.
     */
    CREATED("created"),

    /**
     * State when a payment has been attempted for the order but not yet captured.
     */
    ATTEMPTED("attempted"),

    /**
     * Final state when payment has been successfully authorized and captured.
     */
    PAID("paid");

    private final String value;

    RazorpayOrderStatus(String value) {
        this.value = value;
    }

    private static final Map<String, RazorpayOrderStatus> VALUES_MAP = Arrays.stream(values()).collect(Collectors.toMap(RazorpayOrderStatus::getValue, Function.identity()));


    public static RazorpayOrderStatus fromValue(String value) {
        if (value == null) {
            return null;
        }
        return VALUES_MAP.get(value);
    }


    public static RazorpayOrderStatus requireFromValue(String value) {
        RazorpayOrderStatus status = fromValue(value);
        if (status == null) {
            throw new IllegalArgumentException("Unknown RazorpayOrderStatus value: " + value);
        }
        return status;
    }
}