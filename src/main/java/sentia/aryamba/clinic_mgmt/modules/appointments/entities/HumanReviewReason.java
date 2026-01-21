package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Enum representing reasons why an appointment payment requires human review.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public enum HumanReviewReason {
    EXTERNAL_REFUND_DETECTED("EXTERNAL_REFUND_DETECTED", "External Refund Detected"),
    CAPTURED_POST_CANCELLATION("CAPTURED_POST_CANCELLATION", "Captured Post Cancellation"),
    ;

    private final String value;
    private final String label;

    private static final Map<String, HumanReviewReason> VALUES = Stream.of(values())
            .collect(Collectors.toMap(HumanReviewReason::getValue, s -> s));

    @JsonCreator
    public static HumanReviewReason fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value);
    }

    public static HumanReviewReason requireFromValue(String value) {
        var reason = fromValue(value);
        if (reason == null) {
            throw new IllegalArgumentException("Invalid human review reason: " + value);
        }
        return reason;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
