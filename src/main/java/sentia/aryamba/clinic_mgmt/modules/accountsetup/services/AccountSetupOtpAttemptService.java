package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpSessionStatus;
import sentia.aryamba.clinic_mgmt.modules.otpsession.repos.OtpSessionRepo;

/**
 * Persists failed OTP verification attempts in a separate transaction so
 * retry counters survive the error response returned by the parent flow.
 */
@Service
@Validated
@RequiredArgsConstructor
public class AccountSetupOtpAttemptService {

    private final OtpSessionRepo otpSessionRepo;
    private final AccountSetupConfigHelper accountSetupConfigHelper;

    /**
     * Records one failed attempt and expires the session when the retry budget is exhausted.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public FailedOtpAttemptRes recordFailedAttempt(String otpSessionId, Long facilityId) {
        OtpSessionEntity session = otpSessionRepo.findById(otpSessionId)
                .orElseThrow(() -> new IllegalStateException("OTP session not found while recording failed attempt"));

        int updatedRetryCount = (session.getRetryCount() != null ? session.getRetryCount() : 0) + 1;
        int maxRetries = accountSetupConfigHelper.getOtpMaxRetryAttempts(facilityId);

        session.setRetryCount(updatedRetryCount);

        boolean isRetryLimitExceeded = updatedRetryCount >= maxRetries;
        if (isRetryLimitExceeded) {
            session.setStatus(OtpSessionStatus.EXPIRED);
        }

        otpSessionRepo.save(session);

        int remainingAttempts = Math.max(0, maxRetries - updatedRetryCount);
        return new FailedOtpAttemptRes(remainingAttempts, isRetryLimitExceeded);
    }

    public record FailedOtpAttemptRes(
            int remainingAttempts,
            boolean retryLimitExceeded
    ) {
    }
}
