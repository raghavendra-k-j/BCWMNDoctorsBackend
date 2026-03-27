package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.*;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupState;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupVerificationVerifyReq;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;
import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpCodeEntity;
import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpCodeStatus;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpSessionStatus;
import sentia.aryamba.clinic_mgmt.modules.otpsession.repos.OtpCodeRepo;
import sentia.aryamba.clinic_mgmt.modules.otpsession.repos.OtpSessionRepo;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpGenerator;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
public class AccountSetupVerificationVerifyService {

    private final AccountSetupStateService accountSetupStateService;
    private final OtpSessionRepo otpSessionRepo;
    private final OtpCodeRepo otpCodeRepo;
    private final AccountSetupConfigHelper accountSetupConfigHelper;
    private final EntityManager entityManager;
    private final OtpGenerator otpGenerator;

    /**
     * Verifies the OTP code submitted by the user.
     * Completes the verification layer if the code is correct.
     */
    @Transactional
    public AccountSetupState verifyOtp(
            @NotNull @Valid AccountSetupVerificationVerifyReq req,
            @NotNull @Valid RequestMetadata requestMetadata
    ) {
        // Load the active account setup entity
        AccountSetupEntity accountSetupEntity = accountSetupStateService.requireActiveAccountSetupEntity(req.getAccountSetupId());

        // Fetch the current step to validate against the incoming request
        AccountSetupStep currentStep = accountSetupStateService.getCurrentAccountStep(req.getAccountSetupId());

        // Reject if not a verification step
        if (!currentStep.isVerificationStep()) {
            throw new AccountSetupStepNotMatchException(
                    currentStep,
                    List.of(AccountSetupStep.PRIMARY_VERIFICATION, AccountSetupStep.SECONDARY_VERIFICATION)
            );
        }

        // Validate current step matches request step
        if (!currentStep.equals(req.getCurrentStep())) {
            throw new AccountSetupStepNotMatchException(currentStep, List.of(req.getCurrentStep()));
        }

        // Determine verification mode
        VerificationMode verificationMode = resolveVerificationMode(currentStep, accountSetupEntity);

        // Load & validate OTP session
        OtpSessionEntity otpSessionEntity = requireActiveOtpSession(accountSetupEntity, verificationMode);

        // Enforce retry limit on the session itself
        enforceRetryLimit(otpSessionEntity, accountSetupEntity.getFacilityId());

        // Load current OTP code entity
        OtpCodeEntity currentOtpCode = requireCurrentOtpCode(otpSessionEntity);

        // Match OTP code
        matchOtpCode(req.getOtpCode(), currentOtpCode, otpSessionEntity, accountSetupEntity.getFacilityId());

        // Verification successful -> mark complete
        markVerificationComplete(otpSessionEntity, currentOtpCode, accountSetupEntity, verificationMode);

        // Flush changes
        entityManager.flush();

        // Return updated state
        return accountSetupStateService.getCurrentState(req.getAccountSetupId());
    }

    private VerificationMode resolveVerificationMode(
            AccountSetupStep step,
            AccountSetupEntity entity
    ) {
        if (AccountSetupStep.PRIMARY_VERIFICATION.equals(step)) {
            return entity.getPrimaryVerificationMode();
        }
        if (AccountSetupStep.SECONDARY_VERIFICATION.equals(step)) {
            return accountSetupStateService.getSecondaryVerificationMode(
                    entity.getPrimaryVerificationMode()
            );
        }
        throw new IllegalArgumentException("Unsupported step: " + step);
    }

    private OtpSessionEntity requireActiveOtpSession(
            AccountSetupEntity entity,
            VerificationMode mode
    ) {
        String sessionId = VerificationMode.EMAIL.equals(mode)
                ? entity.getCurrentEmailVerificationSessionId()
                : entity.getCurrentPhoneVerificationSessionId();

        if (sessionId == null) {
            throw new OtpSessionExpiredException();
        }

        OtpSessionEntity otpSessionEntity = otpSessionRepo.findById(sessionId)
                .orElseThrow(OtpSessionExpiredException::new);

        if (OtpSessionStatus.VERIFIED.equals(otpSessionEntity.getStatus())) {
            throw new OtpSessionAlreadyVerifiedException();
        }

        if (otpSessionEntity.isExpiredNow()) {
            throw new OtpSessionExpiredException();
        }

        return otpSessionEntity;
    }

    private void enforceRetryLimit(OtpSessionEntity session, Long facilityId) {
        if (session.getRetryCount() != null &&
                session.getRetryCount() >= accountSetupConfigHelper.getOtpMaxRetryAttempts(facilityId)) {
            throw new OtpRetryLimitExceededException();
        }
    }

    private OtpCodeEntity requireCurrentOtpCode(OtpSessionEntity session) {
        String codeId = session.getCurrentOtpCodeId();
        if (codeId == null) {
            throw new OtpCodeExpiredException();
        }
        OtpCodeEntity codeEntity = otpCodeRepo.findById(codeId).orElseThrow(OtpCodeExpiredException::new);

        if (codeEntity.isExpiredNow()) {
            throw new OtpCodeExpiredException();
        }
        return codeEntity;
    }

    private void matchOtpCode(String submittedCode, OtpCodeEntity storedCode, OtpSessionEntity session, Long facilityId) {
        String storedValue = storedCode.getCode() != null ? storedCode.getCode().trim() : "";
        String submittedValue = submittedCode != null ? submittedCode.trim() : "";

        // Use centralized OTP verification (handles test OTP internally)
        if (!otpGenerator.verifyOtpWithTestSupport(submittedValue, storedValue)) {
            // Increment retry count
            int currentRetries = session.getRetryCount() != null ? session.getRetryCount() : 0;
            session.setRetryCount(currentRetries + 1);
            otpSessionRepo.save(session);

            // Re-enforce limit after increment to correctly expire session if last attempt was just used
            int maxRetries = accountSetupConfigHelper.getOtpMaxRetryAttempts(facilityId);
            int remaining = maxRetries - session.getRetryCount();

            if (remaining <= 0) {
                session.setStatus(OtpSessionStatus.EXPIRED);
                otpSessionRepo.save(session);
                throw new OtpRetryLimitExceededException();
            } else {
                throw new IncorrectOtpException(remaining);
            }
        }
    }

    private void markVerificationComplete(OtpSessionEntity session, OtpCodeEntity otpCode, AccountSetupEntity entity, VerificationMode mode) {
        LocalDateTime now = LocalDateTime.now();
        
        // Update code
        otpCode.setStatus(OtpCodeStatus.VERIFIED);
        otpCode.setVerifiedAt(now);
        otpCodeRepo.save(otpCode);

        // Update session
        session.setStatus(OtpSessionStatus.VERIFIED);
        session.setVerifiedAt(now);
        otpSessionRepo.save(session);

        // Update main entity
        if (VerificationMode.EMAIL.equals(mode)) {
            entity.setEmailVerifiedAt(now);
        } else {
            entity.setPhoneVerifiedAt(now);
        }
    }
}
