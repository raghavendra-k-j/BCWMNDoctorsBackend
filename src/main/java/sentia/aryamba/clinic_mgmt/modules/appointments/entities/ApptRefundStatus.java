package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@AllArgsConstructor
@Getter
public enum ApptRefundStatus {
    PENDING("PENDING", "Pending"),
    PROCESSING("PROCESSING", "Processing"),
    SUCCESS("SUCCESS", "Success"),
    FAILED("FAILED", "Failed"),
    CANCELLED("CANCELLED", "Cancelled");

    private final String value;
    private final String label;

    private static final Map<String, ApptRefundStatus> VALUES = Stream.of(values()).collect(Collectors.toMap(ApptRefundStatus::getValue, s -> s));

    @JsonCreator
    public static ApptRefundStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value);
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}