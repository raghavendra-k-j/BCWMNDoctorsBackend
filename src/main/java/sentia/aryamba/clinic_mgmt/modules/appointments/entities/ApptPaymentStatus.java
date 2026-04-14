package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Lifecycle status of an appointment payment.
 * <p>
 * Status transitions:
 * <ul>
 *   <li>PENDING → SUCCESS: payment fully captured by the merchant.</li>
 *   <li>PENDING → CANCELLED: appointment cancelled before payment was captured.</li>
 *   <li>SUCCESS → CANCELLED: appointment cancelled before confirmation, following a refund.</li>
 * </ul>
 * Free appointments have no payment record — this status does not apply to them.
 * If the appointment is cancelled after confirmation, the payment status remains SUCCESS
 * and is not updated — any refund is tracked separately.
 */
@AllArgsConstructor
@Getter
public enum ApptPaymentStatus {

    /**
     * Payment initiated but not yet captured.
     */
    PENDING("PENDING", "Pending"),

    /**
     * Payment fully captured — funds are with the merchant.
     * If appoinment was cancelled after confirmation, then payment status not updated to CANCELLED, It will remain
     * as SUCCESS only
     */
    SUCCESS("SUCCESS", "Success"),

    /**
     * Payment voided due to appointment cancellation before confirmation.
     * If payment was already captured at this point, this follows a refund.
     */
    CANCELLED("CANCELLED", "Cancelled"),
    ;

    private static final Map<String, ApptPaymentStatus> VALUES = Stream.of(values())
            .collect(Collectors.toMap(ApptPaymentStatus::getValue, s -> s));
    private final String value;
    private final String label;

    /**
     * Returns the matching status for the given value, or {@code null} if blank or unrecognized.
     */
    @JsonCreator
    public static ApptPaymentStatus fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES.get(value.toUpperCase());
    }

    /**
     * Returns the matching status for the given value, or throws if unrecognized.
     */
    public static ApptPaymentStatus requireFromValue(String value) {
        ApptPaymentStatus status = fromValue(value);
        if (status == null) {
            throw new IllegalArgumentException("Invalid ApptPaymentStatus value: '" + value + "'");
        }
        return status;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}