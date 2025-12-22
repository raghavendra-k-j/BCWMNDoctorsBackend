package sentia.aryamba.clinic_mgmt.modules.verification.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.verification.exceptions.VerificationRateLimitException;
import sentia.aryamba.clinic_mgmt.modules.verification.models.RateLimitConfig;

import java.time.LocalDateTime;

/**
 * Shared service for intent-based rate limiting.
 * <p>
 * Each intent (PASSWORD_RESET, EMAIL_VERIFICATION, etc.) can have different
 * rate limit settings configured via RateLimitConfig.
 * <p>
 * Rate limiting is applied on two dimensions:
 * <ul>
 *     <li>IP Address - prevents brute force attacks from a single source</li>
 *     <li>Identifier (email/phone) - prevents OTP spam targeting a single user</li>
 * </ul>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class RateLimitService {

    /**
     * Checks rate limits for a given identifier and IP address.
     * <p>
     * The caller is responsible for querying the current counts from their
     * specific repository. This service only performs the comparison and
     * throws appropriate exceptions.
     *
     * @param identifier     email or phone being verified
     * @param ipAddress      client's IP address
     * @param config         rate limit configuration for the specific intent
     * @param currentIpCount current count of attempts from this IP within the window
     * @param currentIdCount current count of attempts for this identifier within the window
     * @throws VerificationRateLimitException if either limit is exceeded
     */
    public void checkRateLimit(
            String identifier,
            String ipAddress,
            RateLimitConfig config,
            long currentIpCount,
            long currentIdCount
    ) {
        // Check IP-based rate limit
        if (currentIpCount >= config.getMaxRequests()) {
            log.warn("Rate limit exceeded for IP: {} (count: {}, max: {})",
                    ipAddress, currentIpCount, config.getMaxRequests());
            throw new VerificationRateLimitException(
                    "Rate limit exceeded for IP. Please try again later.",
                    VerificationRateLimitException.RateLimitType.IP_ADDRESS,
                    ipAddress,
                    identifier,
                    config.getWindowMinutes(),
                    config.getMaxRequests()
            );
        }

        // Check identifier-based rate limit
        if (currentIdCount >= config.getMaxRequests()) {
            log.warn("Rate limit exceeded for identifier: {} (count: {}, max: {})",
                    maskIdentifier(identifier), currentIdCount, config.getMaxRequests());
            throw new VerificationRateLimitException(
                    "Rate limit exceeded for this account. Please try again later.",
                    VerificationRateLimitException.RateLimitType.IDENTIFIER,
                    ipAddress,
                    identifier,
                    config.getWindowMinutes(),
                    config.getMaxRequests()
            );
        }
    }

    /**
     * Calculates the window start time based on configuration.
     *
     * @param windowMinutes the rate limit window in minutes
     * @return the start time of the current rate limit window
     */
    public LocalDateTime getWindowStart(int windowMinutes) {
        return LocalDateTime.now().minusMinutes(windowMinutes);
    }

    /**
     * Masks an identifier for logging purposes.
     */
    private String maskIdentifier(String identifier) {
        if (identifier == null || identifier.length() < 4) {
            return "****";
        }
        return identifier.substring(0, 2) + "****" + identifier.substring(identifier.length() - 2);
    }
}
