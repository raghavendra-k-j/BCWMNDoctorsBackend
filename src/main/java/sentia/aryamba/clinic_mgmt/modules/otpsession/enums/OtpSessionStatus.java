package sentia.aryamba.clinic_mgmt.modules.otpsession.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Status of an OTP session
 */
@Getter
@AllArgsConstructor
public enum OtpSessionStatus {
    PENDING("PENDING", "Pending"),
    VERIFIED("VERIFIED", "Verified"),
    EXPIRED("EXPIRED", "Expired");

    private final String value;
    private final String label;

    private static final Map<String, OtpSessionStatus> BY_VALUE =
        Stream.of(values()).collect(Collectors.toMap(OtpSessionStatus::getValue, s -> s));

    @JsonCreator
    public static OtpSessionStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return BY_VALUE.get(value);
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}