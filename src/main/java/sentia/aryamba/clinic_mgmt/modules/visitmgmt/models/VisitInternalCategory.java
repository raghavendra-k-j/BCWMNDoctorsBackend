package sentia.aryamba.clinic_mgmt.modules.visitmgmt.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@AllArgsConstructor
@Getter
public enum VisitInternalCategory {
    GYNAE("GYNAE", "Gynaecology Visit"),
    OTHER_VISIT("OTHER_VISIT", "Other Visit"),
    ;

    private final String value;
    private final String label;

    private static final Map<String, VisitInternalCategory> VALUES = Stream.of(values()).collect(Collectors.toMap(VisitInternalCategory::getValue, s -> s));

    @JsonCreator
    public static VisitInternalCategory fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value);
    }

    public static VisitInternalCategory requireFromValue(String value) {
        var category = fromValue(value);
        if (category == null) {
            throw new IllegalArgumentException("Invalid visit internal category: " + value);
        }
        return category;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}