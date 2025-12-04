package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum ApptStatus {
    DRAFT("DRAFT", "Draft"),
    TENTATIVE("TENTATIVE", "Tentative"),
    CONFIRMED("CONFIRMED", "Confirmed"),
    COMPLETED("COMPLETED", "Completed"),
    CANCELLED("CANCELLED", "Cancelled"),
    PENDINGCONFIRMATION("PENDINGCONFIRMATION", "PENDING CONFIRMATION");


    private final String value;
    private final String label;

    ApptStatus(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String value() {
        return value;
    }

    public String label() {
        return label;
    }

    private static final Map<String, ApptStatus> BY_VALUE = Stream.of(values())
            .collect(Collectors.toMap(ApptStatus::value, s -> s));
    private static final Map<String, ApptStatus> BY_LABEL = Stream.of(values())
            .collect(Collectors.toMap(ApptStatus::label, s -> s));

    public static ApptStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static ApptStatus fromLabel(String label) {
        if (label == null || label.isBlank()) return null;
        return BY_LABEL.get(label);
    }

    public static ApptStatus fromValueOrLabel(String any) {
        ApptStatus s = fromValue(any);
        return (s != null) ? s : fromLabel(any);
    }

    public static ApptStatus requireFromValueOrLabel(String any) {
        ApptStatus s = fromValueOrLabel(any);
        if (s == null) throw new IllegalArgumentException("Invalid appointment status: " + any);
        return s;
    }

    public boolean isDraft() {
        return this == DRAFT;
    }

    public boolean isTentative() {
        return this == TENTATIVE;
    }

    public boolean isConfirmed() {
        return this == CONFIRMED;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }

    public boolean isCancelled() {
        return this == CANCELLED;
    }

    public boolean isPending() {
        return this == PENDINGCONFIRMATION;
    }

    @JsonValue
    public String toJson() {
        return value;
    }

    @JsonCreator
    public static ApptStatus fromJson(String value) {
        return fromValue(value);
    }
}
