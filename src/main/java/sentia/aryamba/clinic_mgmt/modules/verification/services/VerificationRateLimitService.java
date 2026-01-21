package sentia.aryamba.clinic_mgmt.modules.verification.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.verification.models.ResendCheckResult;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationBackoffPolicy;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationIntent;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationRateLimitPolicy;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.VerificationRepo;

import java.time.LocalDateTime;

/**
 * Rate Limiting Service for Verification.
 * 
 * Unified service for both email and phone verification rate limits:
 * - Tracks verification attempts per user within a sliding window
 * - Implements backoff timing for OTP resends (fixed then exponential)
 * - Prevents abuse while allowing legitimate retries
 * 
 * Configuration is loaded from IDAConfigHelper based on VerificationIntent.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationRateLimitService {

    private final AppMessageSource ms;
    private final IDAConfigHelper idaConfigHelper;
    private final VerificationRepo verificationRepo;


    /**
     * Check if user can initiate a new verification.
     * Throws HttpException if rate limit exceeded.
     *
     * @param facilityId Facility ID for config lookup
     * @param userType   Staff or Patient
     * @param userId     User's ID (staffId or patientId)
     * @param intent     Verification intent
     * @throws HttpException if rate limit exceeded
     */
    public void checkInitiateRateLimit(Long facilityId, UserType userType, String userId, VerificationIntent intent) {
        VerificationRateLimitPolicy policy = getRateLimitPolicy(facilityId, intent);
        LocalDateTime windowStart = LocalDateTime.now().minusMinutes(policy.getWindowMinutes());

        long currentCount = countUserVerifications(userType, userId, intent, windowStart);

        if (currentCount >= policy.getMaxRequests()) {
            log.debug("Rate limit exceeded for userId={} userType={} intent={} count={} max={}",
                    userId, userType, intent, currentCount, policy.getMaxRequests());

            String title = intent.isPhoneVerification() 
                    ? ms.get(MIdentityAccess.phone_verification_init_failed_title)
                    : ms.get(MIdentityAccess.email_verification_init_failed_title);
            String detail = intent.isPhoneVerification()
                    ? ms.get(MIdentityAccess.phone_verification_rate_limit_exceeded_detail, policy.getWindowMinutes())
                    : ms.get(MIdentityAccess.email_verification_rate_limit_exceeded_detail, policy.getWindowMinutes());

            throw HttpException.fromError(title, HttpError.tooManyRequests(detail));
        }
    }

    /**
     * Check if resend is allowed for a verification session.
     * Validates max OTPs per session and backoff timing.
     *
     * @param facilityId       Facility ID for config lookup
     * @param intent           Verification intent (to determine config source)
     * @param currentOtpCount  Number of OTPs already sent for this verification
     * @param lastOtpCreatedAt When the last OTP was created
     * @return ResendCheckResult with allowed status and timing info
     */
    public ResendCheckResult checkResendAllowed(Long facilityId, VerificationIntent intent, 
            long currentOtpCount, LocalDateTime lastOtpCreatedAt) {
        int maxOtps = getMaxOtpsPerSession(facilityId, intent);

        // Check max OTPs limit
        if (currentOtpCount >= maxOtps) {
            log.debug("Max OTPs exceeded: current={} max={}", currentOtpCount, maxOtps);
            return ResendCheckResult.maxAttemptsExceeded(maxOtps);
        }

        // Calculate backoff delay based on current OTP count
        VerificationBackoffPolicy backoffPolicy = getBackoffPolicy(facilityId, intent);
        long delaySeconds = calculateNextResendDelay((int) currentOtpCount, backoffPolicy);
        LocalDateTime nextResendAt = lastOtpCreatedAt.plusSeconds(delaySeconds);

        // Check if enough time has passed
        if (LocalDateTime.now().isBefore(nextResendAt)) {
            log.debug("Resend blocked: must wait until {}", nextResendAt);
            return ResendCheckResult.mustWait(nextResendAt, (int) currentOtpCount, maxOtps);
        }

        // Resend allowed - calculate delay for the NEXT resend (after this one)
        int nextAttempt = (int) currentOtpCount + 1;
        long nextDelaySeconds = calculateNextResendDelay(nextAttempt, backoffPolicy);

        return ResendCheckResult.allowed(nextAttempt, maxOtps, nextDelaySeconds);
    }

    /**
     * Calculate the delay in seconds before the next resend is allowed.
     */
    public long calculateNextResendDelay(int currentOtpCount, VerificationBackoffPolicy policy) {
        // During fixed phase
        if (currentOtpCount <= policy.getFixedAttempts()) {
            return policy.getFixedIntervalSeconds();
        }

        // Exponential backoff phase
        int exponentialAttempt = currentOtpCount - policy.getFixedAttempts() - 1;
        long delay = policy.getExponentialBaseSeconds() * (long) Math.pow(2, exponentialAttempt);

        // Cap at maximum
        return Math.min(delay, policy.getExponentialMaxSeconds());
    }

    /**
     * Get the delay for initial OTP (after first OTP is sent).
     */
    public long getInitialResendDelay(Long facilityId, VerificationIntent intent) {
        VerificationBackoffPolicy policy = getBackoffPolicy(facilityId, intent);
        return policy.getFixedIntervalSeconds();
    }


    // =====================================================
    // Config Getters (dispatch based on intent)
    // =====================================================

    private VerificationRateLimitPolicy getRateLimitPolicy(Long facilityId, VerificationIntent intent) {
        return intent.isPhoneVerification()
                ? idaConfigHelper.getPhoneVerificationRateLimitPolicy(facilityId)
                : idaConfigHelper.getEmailVerificationRateLimitPolicy(facilityId);
    }

    private VerificationBackoffPolicy getBackoffPolicy(Long facilityId, VerificationIntent intent) {
        return intent.isPhoneVerification()
                ? idaConfigHelper.getPhoneVerificationBackoffPolicy(facilityId)
                : idaConfigHelper.getEmailVerificationBackoffPolicy(facilityId);
    }

    private int getMaxOtpsPerSession(Long facilityId, VerificationIntent intent) {
        return intent.isPhoneVerification()
                ? idaConfigHelper.getPhoneVerificationMaxOtpsPerSession(facilityId)
                : idaConfigHelper.getEmailVerificationMaxOtpsPerSession(facilityId);
    }


    // =====================================================
    // Private Helpers
    // =====================================================

    private long countUserVerifications(UserType userType, String userId, VerificationIntent intent, LocalDateTime since) {
        if (userType.isStaff()) {
            return verificationRepo.countByStaffIdAndIntentSince(Long.parseLong(userId), intent, since);
        } else if (userType.isPatient()) {
            return verificationRepo.countByPatientIdAndIntentSince(userId, intent, since);
        }
        throw new IllegalArgumentException("Unsupported user type: " + userType);
    }
}
