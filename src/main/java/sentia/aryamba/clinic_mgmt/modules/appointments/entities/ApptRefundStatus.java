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
    /** Refund request has been initiated but not yet processed. */
    PENDING("PENDING", "Pending"),

    /** Refund is currently being processed. */
    PROCESSING("PROCESSING", "Processing"),

    /** Refund has been successfully completed and credited. */
    SUCCESS("SUCCESS", "Success"),

    /** Refund attempt failed due to system or bank errors. */
    FAILED("FAILED", "Failed"),

    /** Refund request has been cancelled. */
    CANCELLED("CANCELLED", "Cancelled");

    private final String value;
    private final String label;

    private static final Map<String, ApptRefundStatus> VALUES = Stream.of(values()).collect(Collectors.toMap(ApptRefundStatus::getValue, s -> s));

    @JsonCreator
    public static ApptRefundStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value);
    }

    public static ApptRefundStatus requiredFromValue(String value) {
        ApptRefundStatus status = fromValue(value);
        if (status == null) {
            throw new IllegalArgumentException("Unexpected value '" + value + "' for ApptRefundStatus");
        }
        return status;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}