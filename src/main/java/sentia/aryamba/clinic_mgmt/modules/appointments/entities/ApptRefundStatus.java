package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Status enum for appointment refund records.
 */
public enum ApptRefundStatus {
    PENDING("PENDING", "Pending"),
    PROCESSING("PROCESSING", "Processing"),
    SUCCESS("SUCCESS", "Success"),
    FAILED("FAILED", "Failed"),
    CANCELLED("CANCELLED", "Cancelled");

    private final String value;
    private final String label;

    ApptRefundStatus(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String value() {
        return value;
    }

    public String label() {
        return label;
    }

    private static final Map<String, ApptRefundStatus> BY_VALUE = Stream.of(values())
            .collect(Collectors.toMap(ApptRefundStatus::value, s -> s));
    private static final Map<String, ApptRefundStatus> BY_LABEL = Stream.of(values())
            .collect(Collectors.toMap(ApptRefundStatus::label, s -> s));

    public static ApptRefundStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static ApptRefundStatus fromLabel(String label) {
        if (label == null || label.isBlank()) return null;
        return BY_LABEL.get(label);
    }

    public static ApptRefundStatus fromValueOrLabel(String any) {
        ApptRefundStatus s = fromValue(any);
        return (s != null) ? s : fromLabel(any);
    }

    public static ApptRefundStatus requireFromValueOrLabel(String any) {
        ApptRefundStatus s = fromValueOrLabel(any);
        if (s == null) throw new IllegalArgumentException("Invalid refund status: " + any);
        return s;
    }

    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isProcessing() {
        return this == PROCESSING;
    }

    public boolean isSuccess() {
        return this == SUCCESS;
    }

    public boolean isFailed() {
        return this == FAILED;
    }

    public boolean isCancelled() {
        return this == CANCELLED;
    }

    public boolean isTerminal() {
        return this == SUCCESS || this == FAILED || this == CANCELLED;
    }

    @JsonValue
    public String toJson() {
        return value;
    }

    @JsonCreator
    public static ApptRefundStatus fromJson(String value) {
        return fromValue(value);
    }
}
