package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Explicit restriction details returned in cancellation preview when cancellation is blocked
 * for a business rule outside the cancellation window/status checks.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ApptCancellationRestriction {

    public static final String PATIENT_ONLY_BLOCK_AFTER_BOTH_JOINED = "PATIENT_ONLY_BLOCK_AFTER_BOTH_JOINED";

    private String code;
    private String message;
}
