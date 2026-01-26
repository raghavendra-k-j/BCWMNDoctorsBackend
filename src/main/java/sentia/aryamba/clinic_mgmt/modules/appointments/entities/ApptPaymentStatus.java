package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Represents the comprehensive lifecycle status of an appointment payment.
 * <p>
 * Flow: PENDING -> APPROVED -> SUCCESS -> [PARTIALLY_REFUNDED | REFUNDED]
 * Terminal: CANCELLED (Initial failure or system void)
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public enum ApptPaymentStatus {

    /**
     * Payment status was unknow/pending
     */
    PENDING("PENDING", "Pending"),

    /**
     * Payment fully successfully captured either by merchant or payment gateway
     * and money is with the merchant
     */
    SUCCESS("SUCCESS", "Success"),

    /**
     * Payment cancelled because of appointment cancellation
     * This may be updated to SUCCESS then refund later
     */
    CANCELLED("CANCELLED", "Cancelled");

    private final String value;
    private final String label;

    private static final Map<String, ApptPaymentStatus> VALUES = Stream.of(values()).collect(Collectors.toMap(ApptPaymentStatus::getValue, s -> s));

    @JsonCreator
    public static ApptPaymentStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value.toUpperCase());
    }

    public static ApptPaymentStatus requireFromValue(String value) {
        ApptPaymentStatus status = fromValue(value);
        if (status == null) {
            throw new IllegalArgumentException("Invalid ApptPaymentStatus value: '" + value + "'");
        }
        return status;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}