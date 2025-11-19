package sentia.aryamba.clinic_mgmt.modules.commons.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
public enum PregnancyStatus {

    PREGNANT("PREGNANT", "Pregnant"),
    NOT_PREGNANT("NOT_PREGNANT", "Not Pregnant");

    private final String value;
    private final String label;

    PregnancyStatus(String value, String label) {
        this.value = value;
        this.label = label;
    }

    private static final Map<String, PregnancyStatus> BY_VALUE = Stream.of(values())
            .collect(Collectors.toMap(c -> c.value, c -> c));

    private static final Map<String, PregnancyStatus> BY_LABEL = Stream.of(values())
            .collect(Collectors.toMap(c -> c.label, c -> c));

    public static PregnancyStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static PregnancyStatus fromLabel(String label) {
        if (label == null || label.isBlank()) return null;
        return BY_LABEL.get(label);
    }

    public static PregnancyStatus fromValueOrLabel(String any) {
        PregnancyStatus c = fromValue(any);
        return (c != null) ? c : fromLabel(any);
    }

    public static PregnancyStatus requireFromValueOrLabel(String any) {
        PregnancyStatus c = fromValueOrLabel(any);
        if (c == null) throw new IllegalArgumentException("Invalid pregnancy status: " + any);
        return c;
    }

    @JsonValue
    public String toJson() {
        return value;
    }

    @JsonCreator
    public static PregnancyStatus fromJson(String value) {
        return fromValue(value);
    }
}
