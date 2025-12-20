package sentia.aryamba.clinic_mgmt.modules.messaging.core.models;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum Channels {
    EMAIL("EMAIL"),
    SMS("SMS"),
    WHATSAPP("WHATSAPP");

    private final String value;

    public static Channels fromValue(String value) {
        return Arrays.stream(Channels.values())
                .filter(c -> c.getValue().equalsIgnoreCase(value))
                .findFirst()
                .orElse(null);
    }
}