package sentia.aryamba.clinic_mgmt.modules.commons.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
public enum MenstrualCycle {

    REGULAR("REGULAR", "Regular"),
    IRREGULAR("IRREGULAR", "Irregular"),
    MENOPAUSE("MENOPAUSE", "Menopause"),
    AMENORRHEA("AMENORRHEA", "Amenorrhea"),
    HYSTERECTOMY("HYSTERECTOMY", "Hysterectomy (Surgical)");

    private final String value;
    private final String label;

    MenstrualCycle(String value, String label) {
        this.value = value;
        this.label = label;
    }

    private static final Map<String, MenstrualCycle> BY_VALUE = Stream.of(values())
            .collect(Collectors.toMap(c -> c.value, c -> c));

    private static final Map<String, MenstrualCycle> BY_LABEL = Stream.of(values())
            .collect(Collectors.toMap(c -> c.label, c -> c));

    public static MenstrualCycle fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static MenstrualCycle fromLabel(String label) {
        if (label == null || label.isBlank()) return null;
        return BY_LABEL.get(label);
    }

    public static MenstrualCycle fromValueOrLabel(String any) {
        MenstrualCycle c = fromValue(any);
        return (c != null) ? c : fromLabel(any);
    }

    public static MenstrualCycle requireFromValueOrLabel(String any) {
        MenstrualCycle c = fromValueOrLabel(any);
        if (c == null) throw new IllegalArgumentException("Invalid menstrual cycle: " + any);
        return c;
    }

    public boolean isRegular() {
        return this == REGULAR;
    }

    public boolean isIrregular() {
        return this == IRREGULAR;
    }

    public boolean isMenopause() {
        return this == MENOPAUSE;
    }

    public boolean isAmenorrhea() {
        return this == AMENORRHEA;
    }

    public boolean isHysterectomy() {
        return this == HYSTERECTOMY;
    }

    @JsonValue
    public String toJson() {
        return value;
    }

    @JsonCreator
    public static MenstrualCycle fromJson(String value) {
        return fromValue(value);
    }
}
