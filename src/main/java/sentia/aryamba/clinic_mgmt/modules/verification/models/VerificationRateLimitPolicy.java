package sentia.aryamba.clinic_mgmt.modules.verification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Policy for verification rate limiting.
 *
 * <p>Limits the number of new verification sessions a user can initiate
 * per intent within a sliding time window.</p>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerificationRateLimitPolicy {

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
    public static VerificationRateLimitPolicy defaults() {
        return new VerificationRateLimitPolicy(60, 10);
    }
}
