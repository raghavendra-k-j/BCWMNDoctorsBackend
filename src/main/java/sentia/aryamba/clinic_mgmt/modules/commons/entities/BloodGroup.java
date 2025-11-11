package sentia.aryamba.clinic_mgmt.modules.commons.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum BloodGroup {

    A("A", "A"),
    B("B", "B"),
    AB("AB", "AB"),
    O("O", "O");

    private final String value;
    private final String label;

    BloodGroup(String value, String label) {
        this.value = value;
        this.label = label;
    }

    private static final Map<String, BloodGroup> BY_VALUE = Stream.of(values())
            .collect(Collectors.toMap(bg -> bg.value, bg -> bg));

    private static final Map<String, BloodGroup> BY_LABEL = Stream.of(values())
            .collect(Collectors.toMap(bg -> bg.label, bg -> bg));

    public static BloodGroup fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static BloodGroup fromLabel(String label) {
        if (label == null || label.isBlank()) return null;
        return BY_LABEL.get(label);
    }

    public static BloodGroup fromValueOrLabel(String any) {
        if (any == null || any.isBlank()) return null;
        BloodGroup g = fromValue(any);
        return (g != null) ? g : fromLabel(any);
    }

    public static BloodGroup requireFromValueOrLabel(String any) {
        BloodGroup g = fromValueOrLabel(any);
        if (g == null) throw new IllegalArgumentException("Invalid blood group: " + any);
        return g;
    }

    @JsonValue
    public String toJson() {
        return value;
    }

    @JsonCreator
    public static BloodGroup fromJson(String value) {
        return fromValueOrLabel(value);
    }
}
