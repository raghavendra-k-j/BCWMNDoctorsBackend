package sentia.aryamba.clinic_mgmt.modules.notification.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * List of messaging channels
 * Code Review: COMPLETED
 */
@Getter
@AllArgsConstructor
public enum Channel {
    EMAIL("EMAIL", "Email"),
    SMS("SMS", "SMS"),
    WHATSAPP("WHATSAPP", "WhatsApp");

    private static final Map<String, Channel> BY_VALUE = Stream.of(values()).collect(Collectors.toMap(Channel::getValue, c -> c));
    private final String value;
    private final String label;

    @JsonCreator
    public static Channel fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static Channel requireFromValue(String value) {
        Channel channel = fromValue(value);
        if (channel == null) {
            throw new IllegalArgumentException("Invalid channel value: " + value);
        }
        return channel;
    }

    public static List<Channel> fromStrings(List<String> values) {
        if (values == null || values.isEmpty()) {
            return Collections.emptyList();
        }
        return values.stream()
                .map(Channel::requireFromValue)
                .collect(Collectors.toList());
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonIgnore
    public boolean isMobileChannel() {
        return this == SMS || this == WHATSAPP;
    }
}