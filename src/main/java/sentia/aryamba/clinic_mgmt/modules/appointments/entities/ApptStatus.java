package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Represents the lifecycle status of an appointment.
 * TENTATIVE -> CANCELLED (Terminal)
 * TENTATIVE -> CONFIRMED -> COMPLETED (Terminal)
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public enum ApptStatus {
    TENTATIVE("TENTATIVE", "Tentative"),
    CONFIRMED("CONFIRMED", "Confirmed"),
    COMPLETED("COMPLETED", "Completed"),
    CANCELLED("CANCELLED", "Cancelled"),
    ;

    private final String value;
    private final String label;

    private static final Map<String, ApptStatus> VALUES = Stream.of(values()).collect(Collectors.toMap(ApptStatus::getValue, s -> s));

    @JsonCreator
    public static ApptStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value);
    }

    public static ApptStatus requireFromValue(String value) {
        var status = fromValue(value);
        if (status == null) {
            throw new IllegalArgumentException("Invalid appointment status: " + value);
        }
        return status;
    }


    @JsonValue
    public String getValue() {
        return value;
    }
}
