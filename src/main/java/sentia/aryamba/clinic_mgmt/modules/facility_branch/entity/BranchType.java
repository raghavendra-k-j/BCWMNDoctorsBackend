package sentia.aryamba.clinic_mgmt.modules.facility_branch.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Type of facility branch - Clinic or Hospital
 * Code Review: COMPLETED
 */
@Getter
@AllArgsConstructor
public enum BranchType {
    CLINIC("CLINIC", "Clinic"),
    HOSPITAL("HOSPITAL", "Hospital");

    private final String value;
    private final String label;

    private static final Map<String, BranchType> BY_VALUE = Stream.of(values()).collect(Collectors.toMap(BranchType::getValue, s -> s));

    @JsonCreator
    public static BranchType fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static BranchType requireFromValue(String value) {
        var type = fromValue(value);
        if (type == null) {
            throw new IllegalArgumentException("Invalid branch type: " + value);
        }
        return type;
    }


    @JsonValue
    public String getValue() {
        return value;
    }

}
