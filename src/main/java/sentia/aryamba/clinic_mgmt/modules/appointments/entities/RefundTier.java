package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Refund tier based on cancellation timing relative to appointment start.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public enum RefundTier {
    EARLY("EARLY", "Early Cancellation"),
    LATE("LATE", "Late Cancellation"),
    FULL_REFUND("FULL_REFUND", "Full Refund");

    private final String value;
    private final String label;

    private static final Map<String, RefundTier> VALUES = Stream.of(values())
            .collect(Collectors.toMap(RefundTier::getValue, s -> s));

    @JsonCreator
    public static RefundTier fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value);
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}