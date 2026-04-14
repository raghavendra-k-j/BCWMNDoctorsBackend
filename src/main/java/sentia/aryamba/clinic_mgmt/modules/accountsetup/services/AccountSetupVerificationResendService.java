package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupStepNotMatchException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.OtpResendCooldownException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.OtpSessionAlreadyVerifiedException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.OtpSessionExpiredException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupState;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupVerificationResendReq;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitAction;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;
import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpCodeEntity;
import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpSessionStatus;
import sentia.aryamba.clinic_mgmt.modules.otpsession.repos.OtpCodeRepo;
import sentia.aryamba.clinic_mgmt.modules.otpsession.repos.OtpSessionRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
public class AccountSetupVerificationResendService {

    private final AccountSetupStateService accountSetupStateService;
    private final OtpSessionRepo otpSessionRepo;
    private final OtpCodeRepo otpCodeRepo;
    private final AccountSetupVerificationHelper accountSetupVerificationHelper;
    private final AccountSetupConfigHelper accountSetupConfigHelper;
    private final EntityManager entityManager;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final AccountSetupRateLimitService accountSetupRateLimitService;

    /**
     * Entry point for resending OTP within an existing verification session.
     * <p>
     * Unlike initVerification, this does NOT create a new OTP session.
     * It validates the existing session is still active, enforces cooldown,
     * generates a new OTP code under the same session, and triggers delivery.
     */
    @Transactional
    public AccountSetupState resendVerification(
            @NotNull @Valid AccountSetupVerificationResendReq req,
            @NotNull @Valid RequestMetadata requestMetadata
    ) {
        // Load the active account setup entity, throwing if not found or inactive
        AccountSetupEntity accountSetupEntity = accountSetupStateService.requireActiveAccountSetupEntity(req.getAccountSetupId());

        // Fetch the current step to validate against the incoming request
        AccountSetupStep currentStep = accountSetupStateService.getCurrentAccountStep(req.getAccountSetupId());

        // Reject the request if the current step is not a verification step (primary or secondary)
        if (!currentStep.isVerificationStep()) {
            throw new AccountSetupStepNotMatchException(
                    currentStep,
                    List.of(AccountSetupStep.PRIMARY_VERIFICATION, AccountSetupStep.SECONDARY_VERIFICATION)
            );
        }

        // Validate current step matches request step to prevent out-of-order requests
        if (!currentStep.equals(req.getCurrentStep())) {
            throw new AccountSetupStepNotMatchException(currentStep, List.of(req.getCurrentStep()));
        }

        // Determine whether to verify via EMAIL or PHONE based on the current step
        VerificationMode verificationMode = resolveVerificationMode(currentStep, accountSetupEntity);

        // Look up the existing OTP session for this verification channel
        OtpSessionEntity otpSessionEntity = requireActiveOtpSession(accountSetupEntity, verificationMode);

        accountSetupRateLimitService.checkAndConsume(
                accountSetupEntity.getFacilityId(),
                AccountSetupRateLimitAction.VERIFICATION_RESEND,
                requestMetadata
        );

        // Enforce cooldown between resends to prevent abuse
        enforceCooldown(otpSessionEntity, accountSetupEntity.getFacilityId());

        // Generate a new OTP code under the existing session
        OtpCodeEntity newOtpCodeEntity = createNewOtpCode(otpSessionEntity, accountSetupEntity.getFacilityId());

        // Schedule OTP delivery to run after the transaction commits to avoid sending codes that may be rolled back
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                // Derive fullName from account setup context
                String fullName = deriveFullName(accountSetupEntity);

                accountSetupVerificationHelper.deliverOtpCode(
                        otpSessionEntity,
                        newOtpCodeEntity,
                        accountSetupEntity.getFacilityId(),
                        fullName
                );
            }
        });

        // Flush all pending changes to the database before reading back the updated state
        entityManager.flush();

        // Return the refreshed account setup state to reflect the newly created OTP code
        return accountSetupStateService.getCurrentState(req.getAccountSetupId());
    }


    //#region Verification Mode

    /**
     * Determines the verification mode (EMAIL or PHONE) based on current step.
     * For PRIMARY → uses entity's primaryVerificationMode.
     * For SECONDARY → uses the opposite mode via state service.
     */
    private VerificationMode resolveVerificationMode(
            AccountSetupStep step,
            AccountSetupEntity entity
    ) {
        // Primary verification always uses the mode chosen at account creation time
        if (AccountSetupStep.PRIMARY_VERIFICATION.equals(step)) {
            return entity.getPrimaryVerificationMode();
        }

        // Secondary verification uses the complementary mode (e.g. if primary was EMAIL, secondary is PHONE)
        if (AccountSetupStep.SECONDARY_VERIFICATION.equals(step)) {
            return accountSetupStateService.getSecondaryVerificationMode(
                    entity.getPrimaryVerificationMode()
            );
        }

        // Guard against unsupported steps reaching this method — should never happen in normal flow
        throw new IllegalArgumentException("Unsupported step: " + step);
    }

    //#endregion


    //#region Session Validation

    /**
     * Loads and validates the existing OTP session for the given verification mode.
     * Throws if no session exists, session is expired, or session is already verified.
     *
     * @param entity the account setup entity holding session references
     * @param mode   EMAIL or PHONE — determines which session ID field to read
     * @return the active, non-expired, non-verified OTP session entity
     * @throws OtpSessionExpiredException          if no session exists, or the session is expired
     * @throws OtpSessionAlreadyVerifiedException  if the session has already been verified
     */
    private OtpSessionEntity requireActiveOtpSession(
            AccountSetupEntity entity,
            VerificationMode mode
    ) {
        // Pick the right session ID based on the verification channel being used
        String sessionId = VerificationMode.EMAIL.equals(mode)
                ? entity.getCurrentEmailVerificationSessionId()
                : entity.getCurrentPhoneVerificationSessionId();

        // No session exists — user must call initVerification first
        if (sessionId == null) {
            throw new OtpSessionExpiredException();
        }

        // Load the session from the database
        OtpSessionEntity otpSessionEntity = otpSessionRepo.findById(sessionId)
                .orElseThrow(OtpSessionExpiredException::new);

        // Reject if the session has already been successfully verified
        if (OtpSessionStatus.VERIFIED.equals(otpSessionEntity.getStatus())) {
            throw new OtpSessionAlreadyVerifiedException();
        }

        // Reject if the session is expired (either by status or by time)
        if (otpSessionEntity.isExpiredNow()) {
            throw new OtpSessionExpiredException();
        }

        return otpSessionEntity;
    }

    //#endregion


    //#region Cooldown Enforcement

    /**
     * Checks that enough time has passed since the last OTP code was generated for this session.
     * Prevents rapid-fire resend requests.
     *
     * @param otpSessionEntity the current OTP session
     * @param facilityId       used to look up facility-specific cooldown configuration
     * @throws OtpResendCooldownException if the cooldown period has not elapsed, carrying the nextResendAt timestamp
     */
    private void enforceCooldown(OtpSessionEntity otpSessionEntity, Long facilityId) {
        // Look up the current OTP code to check when it was created
        String currentOtpCodeId = otpSessionEntity.getCurrentOtpCodeId();
        if (currentOtpCodeId == null) {
            // No current code exists — no cooldown to enforce, allow the resend
            return;
        }

        OtpCodeEntity currentOtpCode = otpCodeRepo.findById(currentOtpCodeId).orElse(null);
        if (currentOtpCode == null || currentOtpCode.getCreatedAt() == null) {
            // Code not found or has no creation timestamp — allow the resend
            return;
        }

        // Calculate when the next resend is allowed based on facility configuration
        long cooldownSeconds = accountSetupConfigHelper.getOtpResendCooldownSeconds(facilityId);
        LocalDateTime nextResendAt = currentOtpCode.getCreatedAt().plusSeconds(cooldownSeconds);

        // If we haven't passed the cooldown window yet, reject with the earliest allowed time
        if (LocalDateTime.now().isBefore(nextResendAt)) {
            throw new OtpResendCooldownException(nextResendAt);
        }
    }

    //#endregion


    //#region New OTP Code Creation

    /**
     * Creates a new OTP code under the existing session, and updates the session's currentOtpCodeId.
     * The previous OTP code is NOT expired — it simply becomes stale once currentOtpCodeId points elsewhere.
     *
     * @param otpSessionEntity the existing OTP session to create the code under
     * @param facilityId       used to determine OTP expiry configuration
     * @return the newly persisted OTP code entity
     */
    private OtpCodeEntity createNewOtpCode(OtpSessionEntity otpSessionEntity, Long facilityId) {
        // Generate and persist the new OTP code linked to the existing session
        OtpCodeEntity newOtpCodeEntity = accountSetupVerificationHelper.createOtpEntity(
                facilityId,
                otpSessionEntity.getOtpSessionId()
        );
        otpCodeRepo.save(newOtpCodeEntity);

        // Update the session to point to the new OTP code so verification lookups find the latest code
        otpSessionEntity.setCurrentOtpCodeId(newOtpCodeEntity.getOtpCodeId());
        otpSessionRepo.save(otpSessionEntity);

        return newOtpCodeEntity;
    }

    //#endregion


    //#region Full Name Derivation

    /**
     * Fetches the actual staff or patient entity and returns the full name.
     * Code Review: COMPLETED
     */
    private String deriveFullName(AccountSetupEntity entity) {
        // Fetch the actual entity based on user type
        if (UserType.STAFF.equals(entity.getUserType())) {
            // Staff ID is stored as Long in database
            Long staffId = Long.parseLong(entity.getUserId());
            StaffEntity staff = staffRepo.findByStaffId(staffId).orElseThrow();
            return staff.getFullName();
        } else if (UserType.PATIENT.equals(entity.getUserType())) {
            // Patient ID is stored as String
            PatientEntity patient = patientRepo.findByPatientId(entity.getUserId()).orElseThrow();
            return patient.getFullName();
        }

        throw new IllegalArgumentException("Unsupported user type: " + entity.getUserType());
    }

    //#endregion
}
