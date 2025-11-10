package sentia.aryamba.clinic_mgmt.modules.commons.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum BabyGender {
    MALE("male", "Male"),
    FEMALE("female", "Female"),
    OTHER("other", "Other");

    private final String value;
    private final String label;

    BabyGender(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String value() {
        return value;
    }

    public String label() {
        return label;
    }

    private static final Map<String, BabyGender> BY_VALUE = Stream.of(values())
            .collect(Collectors.toMap(BabyGender::value, g -> g));
    private static final Map<String, BabyGender> BY_LABEL = Stream.of(values())
            .collect(Collectors.toMap(BabyGender::label, g -> g));

    public static BabyGender fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static BabyGender fromLabel(String label) {
        if (label == null || label.isBlank()) return null;
        return BY_LABEL.get(label);
    }

    public static BabyGender fromValueOrLabel(String any) {
        BabyGender g = fromValue(any);
        return (g != null) ? g : fromLabel(any);
    }

    public static BabyGender requireFromValueOrLabel(String any) {
        BabyGender g = fromValueOrLabel(any);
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
    public static BabyGender fromJson(String value) {
        return fromValue(value);
    }
}
