package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Categorizes the specific logic blocker that prevents a refund.
 * * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public enum RefundIneligibleReason {
    BELOW_MIN_AMOUNT("BELOW_MIN_AMOUNT", "Below Minimum Refund Amount"),
    ;

    private final String value;
    private final String label;

    private static final Map<String, RefundIneligibleReason> VALUES = Stream.of(values())
            .collect(Collectors.toMap(s -> s.getValue().toUpperCase(), s -> s));

    @JsonCreator
    public static RefundIneligibleReason fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value.toUpperCase());
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}