package sentia.aryamba.clinic_mgmt.modules.verification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Result of a resend availability check.
 * Contains information about whether resend is allowed and timing details.
 */
@Getter
@AllArgsConstructor
public class ResendCheckResult {

    /** Whether resend is currently allowed */
    private final boolean allowed;

    /** When the next resend will be allowed (if not allowed now) */
    private final LocalDateTime nextResendAt;

    /** Current OTP attempt number (1-indexed) */
    private final int currentAttempt;

    /** Maximum allowed OTP attempts */
    private final int maxAttempts;

    /** Delay in seconds before next resend (after current resend) */
    private final long nextDelaySeconds;

    /** Reason if not allowed: MUST_WAIT or MAX_EXCEEDED */
    private final ResendBlockReason blockReason;


    /**
     * Creates a result indicating resend is allowed.
     */
    public static ResendCheckResult allowed(int nextAttempt, int maxAttempts, long nextDelaySeconds) {
        return new ResendCheckResult(true, null, nextAttempt, maxAttempts, nextDelaySeconds, null);
    }

    /**
     * Creates a result indicating user must wait before resending.
     */
    public static ResendCheckResult mustWait(LocalDateTime nextResendAt, int currentAttempt, int maxAttempts) {
        return new ResendCheckResult(false, nextResendAt, currentAttempt, maxAttempts, 0, ResendBlockReason.MUST_WAIT);
    }

    /**
     * Creates a result indicating max resend attempts exceeded.
     */
    public static ResendCheckResult maxAttemptsExceeded(int maxAttempts) {
        return new ResendCheckResult(false, null, maxAttempts, maxAttempts, 0, ResendBlockReason.MAX_EXCEEDED);
    }

    /** Check if blocked due to needing to wait */
    public boolean isMustWait() {
        return blockReason == ResendBlockReason.MUST_WAIT;
    }

    /** Check if blocked due to max attempts exceeded */
    public boolean isMaxExceeded() {
        return blockReason == ResendBlockReason.MAX_EXCEEDED;
    }

    /** Get remaining resends available */
    public int getRemainingResends() {
        return Math.max(0, maxAttempts - currentAttempt);
    }


    /**
     * Reason why resend is blocked.
     */
    public enum ResendBlockReason {
        /** User must wait for the backoff period to expire */
        MUST_WAIT,
        /** Maximum number of OTPs for this session exceeded */
        MAX_EXCEEDED
    }
}
