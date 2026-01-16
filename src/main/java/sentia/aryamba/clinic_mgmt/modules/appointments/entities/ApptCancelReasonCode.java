package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Reason codes for appointment cancellation.
 */
@Getter
@AllArgsConstructor
public enum ApptCancelReasonCode {
    PATIENT_REQUEST("PATIENT_REQUEST"),
    STAFF_REQUEST("STAFF_REQUEST"),
    PAYMENT_TIMEOUT("PAYMENT_TIMEOUT");

    private final String value;

    private static final Map<String, ApptCancelReasonCode> BY_VALUE = Stream.of(values())
            .collect(Collectors.toMap(ApptCancelReasonCode::getValue, c -> c));

    @JsonCreator
    public static ApptCancelReasonCode fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static ApptCancelReasonCode requireFromValue(String value) {
        var code = fromValue(value);
        if (code == null) {
            throw new IllegalArgumentException("Invalid cancellation reason code: " + value);
        }
        return code;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
