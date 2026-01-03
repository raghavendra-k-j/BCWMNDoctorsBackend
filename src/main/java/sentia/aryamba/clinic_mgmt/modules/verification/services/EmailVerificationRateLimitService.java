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
import sentia.aryamba.clinic_mgmt.modules.verification.models.EmailVerificationBackoffPolicy;
import sentia.aryamba.clinic_mgmt.modules.verification.models.EmailVerificationRateLimitPolicy;
import sentia.aryamba.clinic_mgmt.modules.verification.models.ResendCheckResult;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationIntent;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.VerificationRepo;

import java.time.LocalDateTime;

/**
 * Handles rate limiting and backoff timing for email verification.
 * 
 * <p><b>Rate Limiting Strategy:</b></p>
 * <ul>
 *   <li>Based on User ID (staff_id or patient_id) + Intent</li>
 *   <li>Tracks verification initiations within a sliding window</li>
 *   <li>Prevents abuse while allowing legitimate retries</li>
 * </ul>
 * 
 * <p><b>Backoff Timing Strategy:</b></p>
 * <ul>
 *   <li>First N OTPs (configurable): Fixed interval (e.g., 30 seconds)</li>
 *   <li>Subsequent OTPs: Exponential backoff (60s, 120s, 240s... up to 24 hours)</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailVerificationRateLimitService {

    private final AppMessageSource ms;
    private final IDAConfigHelper idaConfigHelper;
    private final VerificationRepo verificationRepo;


    /**
     * Check if user can initiate a new email verification.
     * Throws HttpException if rate limit exceeded.
     *
     * @param facilityId Facility ID for config lookup
     * @param userType   Staff or Patient
     * @param userId     User's ID (staffId or patientId)
     * @param intent     Verification intent (VERIFY_EMAIL or UPDATE_EMAIL)
     * @throws HttpException if rate limit exceeded
     */
    public void checkInitiateRateLimit(Long facilityId, UserType userType, Long userId, VerificationIntent intent) {
        EmailVerificationRateLimitPolicy policy = idaConfigHelper.getEmailVerificationRateLimitPolicy(facilityId);
        LocalDateTime windowStart = LocalDateTime.now().minusMinutes(policy.getWindowMinutes());

        long currentCount = countUserVerifications(userType, userId, intent, windowStart);

        if (currentCount >= policy.getMaxRequests()) {
            log.debug("Rate limit exceeded for userId={} userType={} intent={} count={} max={}",
                    userId, userType, intent, currentCount, policy.getMaxRequests());

            throw HttpException.fromError(
                    ms.get(MIdentityAccess.email_verification_init_failed_title),
                    HttpError.tooManyRequests(
                            ms.get(MIdentityAccess.email_verification_rate_limit_exceeded_detail, policy.getWindowMinutes())
                    )
            );
        }
    }

    /**
     * Check if resend is allowed for a verification session.
     * Validates:
     * <ol>
     *   <li>Max OTPs per session not exceeded</li>
     *   <li>Backoff timing respected (wait period)</li>
     * </ol>
     *
     * @param facilityId       Facility ID for config lookup
     * @param currentOtpCount  Number of OTPs already sent for this verification
     * @param lastOtpCreatedAt When the last OTP was created
     * @return ResendCheckResult with allowed status and timing info
     */
    public ResendCheckResult checkResendAllowed(Long facilityId, long currentOtpCount, LocalDateTime lastOtpCreatedAt) {
        int maxOtps = idaConfigHelper.getEmailVerificationMaxOtpsPerSession(facilityId);

        // Check max OTPs limit
        if (currentOtpCount >= maxOtps) {
            log.debug("Max OTPs exceeded: current={} max={}", currentOtpCount, maxOtps);
            return ResendCheckResult.maxAttemptsExceeded(maxOtps);
        }

        // Calculate backoff delay based on current OTP count
        EmailVerificationBackoffPolicy backoffPolicy = idaConfigHelper.getEmailVerificationBackoffPolicy(facilityId);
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
     * 
     * <p><b>Algorithm:</b></p>
     * <ul>
     *   <li>OTP 1 to N (fixedAttempts): Fixed interval (e.g., 30 seconds)</li>
     *   <li>OTP N+1 onwards: Exponential backoff
     *     <ul>
     *       <li>OTP N+1: baseSeconds * 2^0 = baseSeconds</li>
     *       <li>OTP N+2: baseSeconds * 2^1 = baseSeconds * 2</li>
     *       <li>OTP N+3: baseSeconds * 2^2 = baseSeconds * 4</li>
     *       <li>... capped at exponentialMaxSeconds</li>
     *     </ul>
     *   </li>
     * </ul>
     * 
     * <p><b>Example with defaults (fixedAttempts=3, fixedInterval=30s, base=60s):</b></p>
     * <pre>
     * OTP 1: wait 30s | OTP 2: wait 30s | OTP 3: wait 30s
     * OTP 4: wait 60s | OTP 5: wait 120s | OTP 6: wait 240s
     * OTP 7: wait 480s | OTP 8: wait 960s | ...
     * </pre>
     *
     * @param currentOtpCount Current OTP number (1-indexed)
     * @param policy          Backoff policy configuration
     * @return Delay in seconds before next resend is allowed
     */
    public long calculateNextResendDelay(int currentOtpCount, EmailVerificationBackoffPolicy policy) {
        // During fixed phase
        if (currentOtpCount <= policy.getFixedAttempts()) {
            return policy.getFixedIntervalSeconds();
        }

        // Exponential backoff phase
        // OTP 4 (if fixedAttempts=3): exponentialAttempt = 4 - 3 - 1 = 0 → base * 2^0 = base
        // OTP 5: exponentialAttempt = 5 - 3 - 1 = 1 → base * 2^1 = base * 2
        // OTP 6: exponentialAttempt = 6 - 3 - 1 = 2 → base * 2^2 = base * 4
        int exponentialAttempt = currentOtpCount - policy.getFixedAttempts() - 1;
        long delay = policy.getExponentialBaseSeconds() * (long) Math.pow(2, exponentialAttempt);

        // Cap at maximum
        return Math.min(delay, policy.getExponentialMaxSeconds());
    }

    /**
     * Get the delay for initial OTP (after first OTP is sent).
     * Used in initiation response.
     */
    public long getInitialResendDelay(Long facilityId) {
        EmailVerificationBackoffPolicy policy = idaConfigHelper.getEmailVerificationBackoffPolicy(facilityId);
        return policy.getFixedIntervalSeconds();
    }


    // =====================================================
    // Private Helpers
    // =====================================================

    private long countUserVerifications(UserType userType, Long userId, VerificationIntent intent, LocalDateTime since) {
        if (userType.isStaff()) {
            return verificationRepo.countByStaffIdAndIntentSince(userId, intent, since);
        } else if (userType.isPatient()) {
            return verificationRepo.countByPatientIdAndIntentSince(userId, intent, since);
        }
        throw new IllegalArgumentException("Unsupported user type: " + userType);
    }
}
