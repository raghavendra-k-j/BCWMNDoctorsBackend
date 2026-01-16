package sentia.aryamba.clinic_mgmt.modules.verification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Policy for OTP resend backoff timing.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerificationBackoffPolicy {

    private int fixedAttempts;
    private int fixedIntervalSeconds;
    private int exponentialBaseSeconds;
    private int exponentialMaxSeconds;

    /**
     * Creates a default backoff policy.
     */
    public static VerificationBackoffPolicy defaults() {
        return new VerificationBackoffPolicy(3, 30, 60, 86400);
    }
}
