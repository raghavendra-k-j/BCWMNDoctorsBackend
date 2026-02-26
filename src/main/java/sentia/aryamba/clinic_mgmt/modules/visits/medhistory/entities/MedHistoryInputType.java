package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Represents the input type for medical history fields.
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public enum MedHistoryInputType {
    SINGLE_SELECT("SINGLE_SELECT", "Single Select"),
    MULTI_SELECT("MULTI_SELECT", "Multi Select"),
    FREE_TEXT("FREE_TEXT", "Free Text"),
    ;

    private final String value;
    private final String label;

    private static final Map<String, MedHistoryInputType> VALUES = Stream.of(values())
            .collect(Collectors.toMap(MedHistoryInputType::getValue, s -> s));

    @JsonCreator
    public static MedHistoryInputType fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value);
    }

    public static MedHistoryInputType requireFromValue(String value) {
        var type = fromValue(value);
        if (type == null) {
            throw new IllegalArgumentException("Invalid medical history input type: " + value);
        }
        return type;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
