package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum ApptPaymentStatus {
    INITIATED("INITIATED", "Initiated"),
    PROCESSING("PROCESSING", "Processing"),
    SUCCESS("SUCCESS", "Success"),
    FAILED("FAILED", "Failed"),
    CANCELLED("CANCELLED", "Cancelled");

    private final String value;
    private final String label;

    ApptPaymentStatus(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String value() {
        return value;
    }

    public String label() {
        return label;
    }

    private static final Map<String, ApptPaymentStatus> BY_VALUE = Stream.of(values())
            .collect(Collectors.toMap(ApptPaymentStatus::value, s -> s));
    private static final Map<String, ApptPaymentStatus> BY_LABEL = Stream.of(values())
            .collect(Collectors.toMap(ApptPaymentStatus::label, s -> s));

    public static ApptPaymentStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static ApptPaymentStatus fromLabel(String label) {
        if (label == null || label.isBlank()) return null;
        return BY_LABEL.get(label);
    }

    public static ApptPaymentStatus fromValueOrLabel(String any) {
        ApptPaymentStatus s = fromValue(any);
        return (s != null) ? s : fromLabel(any);
    }

    public static ApptPaymentStatus requireFromValueOrLabel(String any) {
        ApptPaymentStatus s = fromValueOrLabel(any);
        if (s == null) throw new IllegalArgumentException("Invalid appointment payment status: " + any);
        return s;
    }

    public boolean isInitiated() {
        return this == INITIATED;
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

    @JsonValue
    public String toJson() {
        return value;
    }

    @JsonCreator
    public static ApptPaymentStatus fromJson(String value) {
        return fromValue(value);
    }
}
