package sentia.aryamba.clinic_mgmt.modules.otpsession.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * OTP delivery channels for sending verification codes
 */
@Getter
@AllArgsConstructor
public enum OtpDeliveryChannel {
    EMAIL("EMAIL", "Email"),
    SMS("SMS", "SMS"),
    WHATSAPP("WHATSAPP", "WhatsApp");

    private final String value;
    private final String label;

    private static final Map<String, OtpDeliveryChannel> BY_VALUE =
        Stream.of(values()).collect(Collectors.toMap(OtpDeliveryChannel::getValue, c -> c));

    @JsonCreator
    public static OtpDeliveryChannel fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    public static OtpDeliveryChannel requireFromValue(String value) {
        OtpDeliveryChannel channel = fromValue(value);
        if (channel == null) {
            throw new IllegalArgumentException("Invalid delivery channel: " + value);
        }
        return channel;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    /**
     * Returns true if this is a mobile-based delivery channel (SMS or WhatsApp)
     */
    public boolean isMobileChannel() {
        return this == SMS || this == WHATSAPP;
    }
}