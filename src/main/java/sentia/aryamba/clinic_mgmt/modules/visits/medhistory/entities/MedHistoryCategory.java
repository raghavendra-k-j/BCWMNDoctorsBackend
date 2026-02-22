package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Represents the category for medical history.
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public enum MedHistoryCategory {
    PAST_MEDICAL_HISTORY("PAST_MEDICAL_HISTORY", "Past Medical History"),
    SURGICAL_HISTORY("SURGICAL_HISTORY", "Surgical History"),
    FAMILY_HISTORY("FAMILY_HISTORY", "Family History"),
    PERSONAL_HISTORY("PERSONAL_HISTORY", "Personal History"),
    DRUG_ALLERGIES("DRUG_ALLERGIES", "Drug Allergies"),
    ;

    private final String value;
    private final String label;

    private static final Map<String, MedHistoryCategory> VALUES = Stream.of(values())
            .collect(Collectors.toMap(MedHistoryCategory::getValue, s -> s));

    @JsonCreator
    public static MedHistoryCategory fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value);
    }

    public static MedHistoryCategory requireFromValue(String value) {
        var category = fromValue(value);
        if (category == null) {
            throw new IllegalArgumentException("Invalid medical history category: " + value);
        }
        return category;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
