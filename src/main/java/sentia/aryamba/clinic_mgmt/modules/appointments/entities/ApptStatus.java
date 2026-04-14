package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Lifecycle status of an appointment.
 * <p>
 * Status transitions:
 * <ul>
 *   <li>TENTATIVE → CONFIRMED: payment captured.</li>
 *   <li>TENTATIVE → CANCELLED: payment failed or hold expired.</li>
 *   <li>CONFIRMED → COMPLETED: appointment was attended and closed.</li>
 *   <li>CONFIRMED → CANCELLED: appointment cancelled after confirmation.</li>
 * </ul>
 * Free appointments start directly at CONFIRMED, skipping TENTATIVE entirely.
 */
@AllArgsConstructor
@Getter
public enum ApptStatus {

    /**
     * Appointment is booked but not yet confirmed — awaiting payment.
     */
    TENTATIVE("TENTATIVE", "Tentative"),

    /**
     * Appointment is confirmed — either payment was captured or no payment was required.
     */
    CONFIRMED("CONFIRMED", "Confirmed"),

    /**
     * Appointment has been attended and closed.
     */
    COMPLETED("COMPLETED", "Completed"),

    /**
     * Appointment was cancelled. No further transitions are allowed.
     */
    CANCELLED("CANCELLED", "Cancelled"),
    ;

    private static final Map<String, ApptStatus> VALUES = Stream.of(values())
            .collect(Collectors.toMap(ApptStatus::getValue, s -> s));
    private final String value;
    private final String label;

    /**
     * Returns the matching status for the given value, or {@code null} if blank or unrecognized.
     */
    @JsonCreator
    public static ApptStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value);
    }

    /**
     * Returns the matching status for the given value, or throws if unrecognized.
     */
    public static ApptStatus requireFromValue(String value) {
        ApptStatus status = fromValue(value);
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