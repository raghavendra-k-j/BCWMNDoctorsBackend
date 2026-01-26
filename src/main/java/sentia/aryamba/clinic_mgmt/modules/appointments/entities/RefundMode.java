package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Mode of Refund Processing
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public enum RefundMode {
    PG("PG", "Payment Gateway"),
    OTHER("OTHER", "Other");

    private final String value;
    private final String label;

    private static final Map<String, RefundMode> VALUES = Stream.of(values())
            .collect(Collectors.toMap(RefundMode::getValue, s -> s));

    @JsonCreator
    public static RefundMode fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value);
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}