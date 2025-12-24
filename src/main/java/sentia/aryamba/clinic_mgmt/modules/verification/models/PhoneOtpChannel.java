package sentia.aryamba.clinic_mgmt.modules.verification.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * OTP delivery channel for phone verification.
 */
@AllArgsConstructor
@Getter
public enum PhoneOtpChannel {
    SMS("SMS", "SMS"),
    WHATSAPP("WHATSAPP", "WhatsApp");

    private final String value;
    private final String label;

    private static final Map<String, PhoneOtpChannel> BY_VALUE = Stream.of(values())
            .collect(Collectors.toMap(PhoneOtpChannel::getValue, e -> e));

    public static PhoneOtpChannel fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static PhoneOtpChannel fromJson(String value) {
        return fromValue(value);
    }
}