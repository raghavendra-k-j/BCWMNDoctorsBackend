package sentia.aryamba.clinic_mgmt.modules.verification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Configuration for rate limiting, specific to each intent.
 * Each verification intent (PASSWORD_RESET, EMAIL_VERIFICATION, etc.)
 * can have different rate limit settings.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RateLimitConfig {

    /**
     * Time window in minutes for counting rate limit attempts.
     */
    private int windowMinutes;

    /**
     * Maximum number of OTP requests allowed within the window.
     */
    private int maxRequests;

    /**
     * How long the OTP is valid after generation.
     */
    private int otpExpiryMinutes;

    /**
     * Maximum number of incorrect OTP input attempts before lockout.
     */
    private int maxInputAttempts;
}
