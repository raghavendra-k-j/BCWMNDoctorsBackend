package sentia.aryamba.clinic_mgmt.modules.otpsession.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Status of an individual OTP code
 */
@Getter
@AllArgsConstructor
public enum OtpCodeStatus {
    SENT("SENT", "Sent"),
    VERIFIED("VERIFIED", "Verified");

    private final String value;
    private final String label;

    private static final Map<String, OtpCodeStatus> BY_VALUE =
        Stream.of(values()).collect(Collectors.toMap(OtpCodeStatus::getValue, s -> s));

    @JsonCreator
    public static OtpCodeStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}