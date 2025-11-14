package sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
public enum SlotStatus {

    // Slot is free and can be booked
    AVAILABLE("AVAILABLE", "Available"),

    // Temporarily held during booking/payment, but not yet booked
    ON_HOLD("ON_HOLD", "On Hold"),

    // Slot has a confirmed booking/appointment
    BOOKED("BOOKED", "Booked"),

    // Slot is blocked by system/doctor (leave, block, etc.), not bookable
    UNAVAILABLE("UNAVAILABLE", "Unavailable");

    private final String value;
    private final String label;

    SlotStatus(String value, String label) {
        this.value = value;
        this.label = label;
    }

    // ---- Lookup maps ----

    private static final Map<String, SlotStatus> BY_VALUE = Stream.of(values())
            .collect(Collectors.toMap(SlotStatus::getValue, s -> s));

    private static final Map<String, SlotStatus> BY_LABEL = Stream.of(values())
            .collect(Collectors.toMap(SlotStatus::getLabel, s -> s));

    // ---- Factory methods ----

    public static SlotStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static SlotStatus fromLabel(String label) {
        if (label == null || label.isBlank()) return null;
        return BY_LABEL.get(label);
    }

    public static SlotStatus fromValueOrLabel(String any) {
        if (any == null || any.isBlank()) return null;
        SlotStatus s = fromValue(any);
        return (s != null) ? s : fromLabel(any);
    }

    public static SlotStatus requireFromValueOrLabel(String any) {
        SlotStatus s = fromValueOrLabel(any);
        if (s == null) throw new IllegalArgumentException("Invalid slot status: " + any);
        return s;
    }

    @JsonValue
    public String toJson() {
        return value;
    }

    @JsonCreator
    public static SlotStatus fromJson(String value) {
        return fromValueOrLabel(value);
    }
}