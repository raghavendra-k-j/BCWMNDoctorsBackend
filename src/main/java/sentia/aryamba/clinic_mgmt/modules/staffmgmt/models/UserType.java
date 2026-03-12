package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * User Type Enum
 * STAFF
 * PATIENT
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public enum UserType {
    STAFF("STAFF", "Staff"),
    PATIENT("PATIENT", "Patient");

    private final String value;
    private final String label;

    private static final Map<String, UserType> VALUES_MAP = Stream.of(values()).collect(Collectors.toMap(UserType::getValue, g -> g));

    @JsonCreator
    public static UserType fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES_MAP.get(value.toUpperCase());
    }

    public static UserType requireFromValue(String value) {
        UserType g = fromValue(value);
        if (g == null) throw new IllegalArgumentException("Invalid user type value: " + value);
        return g;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    public boolean isStaff() {
        return this == STAFF;
    }

    public boolean isPatient() {
        return this == PATIENT;
    }
}
