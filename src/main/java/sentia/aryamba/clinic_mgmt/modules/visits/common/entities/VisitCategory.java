package sentia.aryamba.clinic_mgmt.modules.visits.common.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Represents the visit category.
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public enum VisitCategory {
    GYNAE("GYNAE", "Gynae"),
    OBSTETRICS("OBSTETRICS", "Obstetrics"),
    ;

    private final String value;
    private final String label;

    private static final Map<String, VisitCategory> VALUES = Stream.of(values())
            .collect(Collectors.toMap(VisitCategory::getValue, s -> s));

    @JsonCreator
    public static VisitCategory fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value);
    }

    public static VisitCategory requireFromValue(String value) {
        var category = fromValue(value);
        if (category == null) {
            throw new IllegalArgumentException("Invalid visit category: " + value);
        }
        return category;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
