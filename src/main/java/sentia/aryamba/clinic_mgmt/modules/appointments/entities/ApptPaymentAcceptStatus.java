package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Represents the internal verification and acceptance status of an appointment payment.
 * <li>UNKNOW -> APPROVED</li>
 * <li>UNKNOW -> RECEIVED</li>
 * <li>UNKNOW -> RECEIVED_POST_CANCELLATION</li>
 * <li>APPROVED -> RECEIVED</li>
 * <li>APPROVED -> RECEIVED_POST_CANCELLATION</li>
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public enum ApptPaymentAcceptStatus {

    UNKNOWN("UNKNOWN", "Unknown"),
    APPROVED("APPROVED", "Approved"),
    RECEIVED("RECEIVED", "Received"),
    RECEIVED_POST_CANCELLATION("RECEIVED_POST_CANCELLATION", "Received After Cancellation");

    private final String value;
    private final String label;

    private static final Map<String, ApptPaymentAcceptStatus> VALUES = Stream.of(values())
            .collect(Collectors.toMap(ApptPaymentAcceptStatus::getValue, s -> s));

    @JsonCreator
    public static ApptPaymentAcceptStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value.toUpperCase());
    }

    public static ApptPaymentAcceptStatus requireFromValue(String value) {
        ApptPaymentAcceptStatus status = fromValue(value);
        if (status == null) {
            throw new IllegalArgumentException("Invalid ApptPaymentAcceptStatus value: '" + value + "'");
        }
        return status;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}