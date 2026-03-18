package sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Code Review: COMPLETED
 * TODO: Rename the values to uppercase for consistency
 */
@Getter
@AllArgsConstructor
public enum SlotStatus {

    /**
     * Slot is free and can be booked
     */
    AVAILABLE("Available", "Available"),

    /**
     * Temporarily held during booking/payment, but not yet booked
     */
    ON_HOLD("On Hold", "On Hold"),

    /**
     * Slot has a confirmed booking/appointment
     */
    BOOKED("Booked", "Booked"),

    /**
     * Slot is blocked by system/doctor (leave, block, etc.), not bookable
     */
    UNAVAILABLE("Unavailable", "Unavailable"),

    COMPLETED("Completed", "Completed");


    private final String value;
    private final String label;


    private static final Map<String, SlotStatus> VALUES = Stream.of(values()).collect(Collectors.toMap(SlotStatus::getValue, s -> s));


    @JsonCreator
    public static SlotStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value);
    }

    public static SlotStatus requireFromValue(String value) {
        SlotStatus status = fromValue(value);
        if (status == null) {
            throw new IllegalArgumentException("Invalid value for SlotStatus: " + value);
        }
        return status;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}