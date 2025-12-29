package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.commons.models.RateLimitConfig;

/**
 * Rate limiting service specific to password reset operations.
 * Throws HttpException directly for consistency with other password reset errors.
 */
@Service
@RequiredArgsConstructor
public class PasswordResetRateLimitService {

    private final AppMessageSource ms;

    /**
     * Checks rate limits for a given identifier and IP address.
     * Throws HttpException if either limit is exceeded.
     *
     * @param identifier     email or phone being reset
     * @param ipAddress      client's IP address
     * @param config         rate limit configuration
     * @param currentIpCount current count of attempts from this IP within the window
     * @param currentIdCount current count of attempts for this identifier within the window
     * @throws HttpException if rate limit is exceeded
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
            throw HttpException.fromError(
                    ms.get(MIdentityAccess.password_reset_initiate_failed_title),
                    HttpError.tooManyRequests(ms.get(MIdentityAccess.password_reset_rate_limit_ip_detail, config.getWindowMinutes()))
            );
        }

        // Check identifier-based rate limit
        if (currentIdCount >= config.getMaxRequests()) {
            throw HttpException.fromError(
                    ms.get(MIdentityAccess.password_reset_initiate_failed_title),
                    HttpError.tooManyRequests(ms.get(MIdentityAccess.password_reset_rate_limit_identifier_detail, config.getWindowMinutes()))
            );
        }
    }
}

