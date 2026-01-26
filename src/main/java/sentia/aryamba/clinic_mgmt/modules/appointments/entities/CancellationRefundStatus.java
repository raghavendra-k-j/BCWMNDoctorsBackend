package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Represents the lifecycle of a refund process triggered during appointment cancellation.
 * * Flow:
 * CREATED -> INELIGIBLE (Terminal: Logic blocked via RefundIneligibleReason)
 * CREATED -> PROCESSING -> COMPLETED (Terminal)
 * PROCESSING -> FAILED (Retractable) -> PROCESSING
 * * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public enum CancellationRefundStatus {
    CREATED("CREATED", "Created"),
    PROCESSING("PROCESSING", "Processing"),
    COMPLETED("COMPLETED", "Completed"),
    FAILED("FAILED", "Failed"),
    INELIGIBLE("INELIGIBLE", "Ineligible");

    private final String value;
    private final String label;

    private static final Map<String, CancellationRefundStatus> VALUES = Stream.of(values()).collect(Collectors.toMap(s -> s.getValue().toUpperCase(), s -> s));

    @JsonCreator
    public static CancellationRefundStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value.toUpperCase());
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}