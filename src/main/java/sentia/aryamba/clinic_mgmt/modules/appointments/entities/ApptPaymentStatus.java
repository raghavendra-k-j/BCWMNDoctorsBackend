package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Represents the lifecycle status of an appointment payment.
 *
 * <p>Status flow:
 * <pre>
 * PENDING
 *   ↓
 * SUCCESS | CANCELLED
 * </pre>
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public enum ApptPaymentStatus {

    PENDING("PENDING", "Pending"),
    SUCCESS("SUCCESS", "Success"),
    CANCELLED("CANCELLED", "Cancelled");

    private final String value;
    private final String label;

    private static final Map<String, ApptPaymentStatus> VALUES = Stream.of(values()).collect(Collectors.toMap(ApptPaymentStatus::getValue, s -> s));

    @JsonCreator
    public static ApptPaymentStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value);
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
