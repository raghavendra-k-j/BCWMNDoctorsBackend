package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum UserType {
    STAFF("STAFF", "Staff"),
    PATIENT("PATIENT", "Patient");

    private final String value;
    private final String label;

    UserType(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String value() {
        return value;
    }

    public String label() {
        return label;
    }

    private static final Map<String, UserType> BY_VALUE = Stream.of(values())
            .collect(Collectors.toMap(UserType::value, g -> g));
    private static final Map<String, UserType> BY_LABEL = Stream.of(values())
            .collect(Collectors.toMap(UserType::label, g -> g));

    public static UserType fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static UserType fromLabel(String label) {
        if (label == null || label.isBlank()) return null;
        return BY_LABEL.get(label);
    }

    public static UserType fromValueOrLabel(String any) {
        UserType g = fromValue(any);
        return (g != null) ? g : fromLabel(any);
    }

    public static UserType requireFromValueOrLabel(String any) {
        UserType g = fromValueOrLabel(any);
        if (g == null) throw new IllegalArgumentException("Invalid user type: " + any);
        return g;
    }

    public boolean isStaff() {
        return this == STAFF;
    }

    public boolean isPatient() {
        return this == PATIENT;
    }

    @JsonValue
    public String toJson() {
        return value;
    }

    @JsonCreator
    public static UserType fromJson(String value) {
        return fromValue(value);
    }
}
