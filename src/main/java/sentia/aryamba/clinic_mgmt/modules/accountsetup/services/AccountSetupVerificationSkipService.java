package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupStepNotMatchException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.VerificationAlreadyCompletedException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.VerificationAlreadySkippedException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.VerificationSkipNotAllowedException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupState;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupVerificationSkipReq;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
public class AccountSetupVerificationSkipService {

    private final AccountSetupStateService accountSetupStateService;
    private final EntityManager entityManager;

    /**
     * Skips the verification step if configuration allows it.
     * Primary verification is never skippable.
     */
    @Transactional
    public AccountSetupState skipVerification(
            @NotNull @Valid AccountSetupVerificationSkipReq req,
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

        // Primary verification is NEVER skippable
        if (AccountSetupStep.PRIMARY_VERIFICATION.equals(currentStep)) {
            throw new VerificationSkipNotAllowedException("Primary verification cannot be skipped");
        }

        // Secondary verification is skippable if allowed by configuration
        VerificationMode verificationMode = resolveVerificationMode(currentStep, accountSetupEntity);
        checkMustVerify(verificationMode, accountSetupEntity);

        // Idempotency guards
        checkAlreadyVerified(accountSetupEntity, verificationMode, currentStep);
        checkAlreadySkipped(accountSetupEntity, verificationMode, currentStep);

        // Mark as skipped
        markSkipped(accountSetupEntity, verificationMode);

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

    private void checkMustVerify(VerificationMode mode, AccountSetupEntity entity) {
        boolean mustVerify;
        if (VerificationMode.EMAIL.equals(mode)) {
            mustVerify = accountSetupStateService.getMustVerifyEmail(entity.getUserType(), entity.getFacilityId());
        } else {
            mustVerify = accountSetupStateService.getMustVerifyPhone(entity.getUserType(), entity.getFacilityId());
        }
        
        if (mustVerify) {
            throw new VerificationSkipNotAllowedException("Configuration requires this verification");
        }
    }

    private void checkAlreadyVerified(AccountSetupEntity entity, VerificationMode mode, AccountSetupStep step) {
        if (VerificationMode.EMAIL.equals(mode) && entity.getEmailVerifiedAt() != null) {
            throw new VerificationAlreadyCompletedException(step);
        }
        if (VerificationMode.PHONE.equals(mode) && entity.getPhoneVerifiedAt() != null) {
            throw new VerificationAlreadyCompletedException(step);
        }
    }

    private void checkAlreadySkipped(AccountSetupEntity entity, VerificationMode mode, AccountSetupStep step) {
        if (VerificationMode.EMAIL.equals(mode) && entity.getEmailVerificationSkippedAt() != null) {
            throw new VerificationAlreadySkippedException(step);
        }
        if (VerificationMode.PHONE.equals(mode) && entity.getPhoneVerificationSkippedAt() != null) {
            throw new VerificationAlreadySkippedException(step);
        }
    }

    private void markSkipped(AccountSetupEntity entity, VerificationMode mode) {
        if (VerificationMode.EMAIL.equals(mode)) {
            entity.setEmailVerificationSkippedAt(LocalDateTime.now());
        } else {
            entity.setPhoneVerificationSkippedAt(LocalDateTime.now());
        }
    }
}
