package sentia.aryamba.clinic_mgmt.modules.verification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Policy for email verification rate limiting.
 * 
 * <p>Limits the number of new verification sessions a user can initiate
 * per intent within a sliding time window.</p>
 * 
 * <p>This prevents abuse scenarios where a user repeatedly refreshes
 * the verification page to generate new verification sessions,
 * incurring email sending costs.</p>
 * 
 * <p>Example: With windowMinutes=60 and maxRequests=10, a user can
 * initiate at most 10 email verification requests per hour for the
 * same intent (e.g., VERIFY_EMAIL).</p>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerificationRateLimitPolicy {

    /**
     * Time window in minutes for rate limiting.
     * Default: 60 minutes (1 hour)
     */
    private int windowMinutes;

    /**
     * Maximum number of verification requests allowed within the window.
     * Default: 10 requests
     */
    private int maxRequests;


    /**
     * Creates a default rate limit policy.
     */
    public static EmailVerificationRateLimitPolicy defaults() {
        return new EmailVerificationRateLimitPolicy(60, 10);
    }
}
