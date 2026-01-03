package sentia.aryamba.clinic_mgmt.modules.verification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Policy for OTP resend backoff timing.
 * 
 * <p>Backoff Behavior:</p>
 * <ul>
 *   <li>First N attempts (fixedAttempts): Fixed interval (e.g., 30 seconds)</li>
 *   <li>Subsequent attempts: Exponential backoff starting from exponentialBaseSeconds
 *       <ul>
 *         <li>Attempt N+1: base * 2^0 = base seconds</li>
 *         <li>Attempt N+2: base * 2^1 = base * 2 seconds</li>
 *         <li>Attempt N+3: base * 2^2 = base * 4 seconds</li>
 *         <li>...capped at exponentialMaxSeconds</li>
 *       </ul>
 *   </li>
 * </ul>
 * 
 * <p>Example with defaults:</p>
 * <pre>
 * OTP 1-3: 30 seconds wait
 * OTP 4: 60 seconds (1 min)
 * OTP 5: 120 seconds (2 min)
 * OTP 6: 240 seconds (4 min)
 * OTP 7: 480 seconds (8 min)
 * ...up to 24 hours max
 * </pre>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerificationBackoffPolicy {

    /**
     * Number of initial attempts that use the fixed interval.
     * Default: 3 (first 3 OTPs use fixed 30-second delay)
     */
    private int fixedAttempts;

    /**
     * Fixed interval in seconds for the first N (fixedAttempts) OTPs.
     * Default: 30 seconds
     */
    private int fixedIntervalSeconds;

    /**
     * Base interval in seconds for exponential backoff after fixed attempts.
     * Default: 60 seconds (1 minute)
     */
    private int exponentialBaseSeconds;

    /**
     * Maximum interval in seconds for exponential backoff (cap).
     * Default: 86400 seconds (24 hours)
     */
    private int exponentialMaxSeconds;


    /**
     * Creates a default backoff policy.
     */
    public static EmailVerificationBackoffPolicy defaults() {
        return new EmailVerificationBackoffPolicy(3, 30, 60, 86400);
    }
}
