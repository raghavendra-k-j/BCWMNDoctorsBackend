package sentia.aryamba.clinic_mgmt.modules.commons.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum RhFactor {

    POSITIVE("Positive", "+"),
    NEGATIVE("Negative", "-");

    private final String value;
    private final String label;

    RhFactor(String value, String label) {
        this.value = value;
        this.label = label;
    }

    private static final Map<String, RhFactor> BY_VALUE = Stream.of(values())
            .collect(Collectors.toMap(rh -> rh.value, rh -> rh));

    private static final Map<String, RhFactor> BY_LABEL = Stream.of(values())
            .collect(Collectors.toMap(rh -> rh.label, rh -> rh));

    public static RhFactor fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static RhFactor fromLabel(String label) {
        if (label == null || label.isBlank()) return null;
        return BY_LABEL.get(label);
    }

    public static RhFactor fromValueOrLabel(String any) {
        if (any == null || any.isBlank()) return null;
        RhFactor r = fromValue(any);
        return (r != null) ? r : fromLabel(any);
    }

    public static RhFactor requireFromValueOrLabel(String any) {
        RhFactor r = fromValueOrLabel(any);
        if (r == null) throw new IllegalArgumentException("Invalid Rh factor: " + any);
        return r;
    }

    @JsonValue
    public String toJson() {
        return value;
    }

    @JsonCreator
    public static RhFactor fromJson(String value) {
        return fromValueOrLabel(value);
    }
}
