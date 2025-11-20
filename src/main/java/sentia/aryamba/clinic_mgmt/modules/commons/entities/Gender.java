package sentia.aryamba.clinic_mgmt.modules.commons.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum Gender {
    MALE("MALE", "Male"),
    FEMALE("FEMALE", "Female"),
    OTHER("OTHER", "Other");

    private final String value;
    private final String label;

    Gender(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String value() {
        return value;
    }

    public String label() {
        return label;
    }

    private static final Map<String, Gender> BY_VALUE = Stream.of(values())
            .collect(Collectors.toMap(Gender::value, g -> g));
    private static final Map<String, Gender> BY_LABEL = Stream.of(values())
            .collect(Collectors.toMap(Gender::label, g -> g));

    public static Gender fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static Gender fromLabel(String label) {
        if (label == null || label.isBlank()) return null;
        return BY_LABEL.get(label);
    }

    public static Gender fromValueOrLabel(String any) {
        Gender g = fromValue(any);
        return (g != null) ? g : fromLabel(any);
    }

    public static Gender requireFromValueOrLabel(String any) {
        Gender g = fromValueOrLabel(any);
        if (g == null) throw new IllegalArgumentException("Invalid gender: " + any);
        return g;
    }

    public boolean isMale() {
        return this == MALE;
    }

    public boolean isFemale() {
        return this == FEMALE;
    }

    public boolean isOther() {
        return this == OTHER;
    }

    @JsonValue
    public String toJson() {
        return value;
    }

    @JsonCreator
    public static Gender fromJson(String value) {
        return fromValue(value);
    }
}
