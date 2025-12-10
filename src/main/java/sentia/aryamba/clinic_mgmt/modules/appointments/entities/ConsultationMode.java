package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@AllArgsConstructor
public enum ConsultationMode {
    ONLINE("ONLINE", "Online"),
    OFFLINE("OFFLINE", "Offline");

    private final String value;
    private final String label;

    private static final Map<String, ConsultationMode> BY_VALUE = Stream.of(values()).collect(Collectors.toMap(ConsultationMode::getValue, s -> s));

    public static ConsultationMode fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    @JsonValue
    public String toJson() {
        return value;
    }

    @JsonCreator
    public static ConsultationMode fromJson(String value) {
        return fromValue(value);
    }
}
