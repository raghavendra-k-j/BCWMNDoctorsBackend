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
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupState;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupVerificationInitReq;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;
import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpCodeEntity;
import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpDeliveryChannel;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpSessionStatus;
import sentia.aryamba.clinic_mgmt.modules.otpsession.repos.OtpCodeRepo;
import sentia.aryamba.clinic_mgmt.modules.otpsession.repos.OtpSessionRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
public class AccountSetupVerificationInitService {

    private final AccountSetupStateService accountSetupStateService;
    private final OtpSessionRepo otpSessionRepo;
    private final OtpCodeRepo otpCodeRepo;
    private final AccountSetupVerificationHelper accountSetupVerificationHelper;
    private final EntityManager entityManager;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;

    /**
     * Entry point for initiating verification (primary or secondary).
     * <p>
     * Validates account setup state, resolves the correct verification mode (email/phone),
     * prepares the OTP target (identifier + channel), creates OTP session + code,
     * and triggers OTP delivery after transaction commit.
     */
    @Transactional
    public AccountSetupState initVerification(
            @NotNull @Valid AccountSetupVerificationInitReq req,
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

        // Resolve the concrete OTP target (email/phone address + delivery channel)
        CreateOtpSessionTargetDataRes targetData = resolveTargetData(
                accountSetupEntity,
                currentStep,
                verificationMode,
                req.getIdentifier(),
                req.getOtpDeliveryChannel()
        );

        // Expire any previously active OTP session for this channel to enforce single active session
        expireExistingSession(accountSetupEntity, verificationMode);

        // Build the OTP session creation request from resolved target data and request metadata
        CrateOtpSessionReq crateOtpSessionReq = new CrateOtpSessionReq(
                accountSetupEntity,
                targetData.otpDeliveryChannel(),
                targetData.email(),
                targetData.phone(),
                requestMetadata.getIpAddress(),
                requestMetadata.getUserAgent()
        );

        // Persist the new OTP session and its initial OTP code
        CreateOtpSessionRes createOtpSessionRes = createOtpSession(crateOtpSessionReq);

        // Schedule OTP delivery to run after the transaction commits to avoid sending codes that may be rolled back
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                // Derive fullName from account setup context
                String fullName = deriveFullName(accountSetupEntity);

                accountSetupVerificationHelper.deliverOtpCode(
                        createOtpSessionRes.otpSessionEntity(),
                        createOtpSessionRes.otpCodeEntity(),
                        accountSetupEntity.getFacilityId(),
                        fullName
                );
            }
        });

        // Flush all pending changes to the database before reading back the updated state
        entityManager.flush();

        // Return the refreshed account setup state to reflect newly created session
        return accountSetupStateService.getCurrentState(req.getAccountSetupId());
    }

    //#region Verification Mode

    /**
     * Determines the verification mode (EMAIL or PHONE) based on current step.
     * <p>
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


    //#region Target Resolution

    /**
     * Resolves final OTP target data (email/phone + delivery channel).
     * <p>
     * Applies rules:
     * - Primary step ignores client identifier (uses entity value)
     * - Secondary step allows override via identifier
     * - Email → always EMAIL channel
     * - Phone → resolved via helper/config or user preference
     */
    private CreateOtpSessionTargetDataRes resolveTargetData(
            AccountSetupEntity entity,
            AccountSetupStep step,
            VerificationMode mode,
            String identifier,
            OtpDeliveryChannel userPreferredChannel
    ) {
        // Delegate to email-specific resolution when verification mode is EMAIL
        if (VerificationMode.EMAIL.equals(mode)) {
            return resolveEmailTarget(entity, step, identifier);
        }

        // Delegate to phone-specific resolution when verification mode is PHONE
        if (VerificationMode.PHONE.equals(mode)) {
            return resolvePhoneTarget(entity, step, identifier, userPreferredChannel);
        }

        // Guard against unrecognised verification modes being passed in
        throw new IllegalArgumentException("Unsupported verification mode: " + mode);
    }

    /**
     * Resolves email target for OTP generation.
     * <p>
     * Primary → strictly uses stored email.
     * Secondary → allows override and updates entity if new identifier is provided.
     */
    private CreateOtpSessionTargetDataRes resolveEmailTarget(
            AccountSetupEntity entity,
            AccountSetupStep step,
            String identifier
    ) {
        String email;

        if (AccountSetupStep.PRIMARY_VERIFICATION.equals(step)) {
            // Primary step: always use the email already on record, client identifier is ignored
            email = entity.getEmail();
        } else {
            // Secondary step: prefer the client-supplied identifier, fall back to the stored email
            email = (identifier != null && !identifier.isBlank())
                    ? identifier
                    : entity.getEmail();

            // Persist the new email on the entity if the client supplied an override
            if (identifier != null && !identifier.isBlank()) {
                entity.setEmail(identifier);
            }
        }

        // Email must be present at this point; fail fast with a clear message if it is missing
        if (email == null || email.isBlank()) {
            throw new IllegalStateException("Email is required for EMAIL verification");
        }

        // Email verification always uses the EMAIL channel — no channel negotiation needed
        return new CreateOtpSessionTargetDataRes(email, null, OtpDeliveryChannel.EMAIL);
    }

    /**
     * Resolves phone target for OTP generation.
     * <p>
     * Primary → strictly uses stored phone.
     * Secondary → allows override and updates entity if new identifier is provided.
     * Delivery channel is resolved via helper using config or user preference.
     */
    private CreateOtpSessionTargetDataRes resolvePhoneTarget(
            AccountSetupEntity entity,
            AccountSetupStep step,
            String identifier,
            OtpDeliveryChannel userPreferredChannel
    ) {
        String phone;

        if (AccountSetupStep.PRIMARY_VERIFICATION.equals(step)) {
            // Primary step: always use the phone already on record, client identifier is ignored
            phone = entity.getPhone();
        } else {
            // Secondary step: prefer the client-supplied identifier, fall back to the stored phone
            phone = (identifier != null && !identifier.isBlank())
                    ? identifier
                    : entity.getPhone();

            // Persist the new phone on the entity if the client supplied an override
            if (identifier != null && !identifier.isBlank()) {
                entity.setPhone(identifier);
            }
        }

        // Phone must be present at this point; fail fast with a clear message if it is missing
        if (phone == null || phone.isBlank()) {
            throw new IllegalStateException("Phone is required for PHONE verification");
        }

        // Resolve the delivery channel (SMS/WhatsApp/etc.) based on facility config and user preference
        OtpDeliveryChannel channel =
                accountSetupVerificationHelper.resolvePhoneOtpDeliveryChannel(
                        entity.getFacilityId(),
                        entity.getUserType(),
                        userPreferredChannel
                );

        return new CreateOtpSessionTargetDataRes(null, phone, channel);
    }

    //#endregion


    //#region Session Handling

    /**
     * Expires any existing OTP session for the given verification mode.
     * <p>
     * Ensures only one active session exists per channel (email/phone).
     * Old session is marked as EXPIRED before creating a new one.
     */
    private void expireExistingSession(
            AccountSetupEntity entity,
            VerificationMode mode
    ) {
        // Pick the right session ID based on the verification channel being used
        String sessionId = VerificationMode.EMAIL.equals(mode)
                ? entity.getCurrentEmailVerificationSessionId()
                : entity.getCurrentPhoneVerificationSessionId();

        // Nothing to expire if no prior session exists for this channel
        if (sessionId == null) return;

        // Mark the existing session as EXPIRED so it can no longer be used for code submission
        otpSessionRepo.findById(sessionId).ifPresent(session -> {
            session.setStatus(OtpSessionStatus.EXPIRED);
            otpSessionRepo.save(session);
        });
    }

    /**
     * Creates OTP session and corresponding OTP code.
     * <p>
     * Persists both entities, links them, and updates AccountSetupEntity
     * with the latest session reference based on delivery channel.
     */
    private CreateOtpSessionRes createOtpSession(CrateOtpSessionReq req) {

        // Build the OTP session entity with connection metadata (IP, user agent) for audit purposes
        OtpSessionEntity otpSessionEntity =
                accountSetupVerificationHelper.createOtpSessionEntity(
                        req.accountSetupEntity().getFacilityId(),
                        req.email(),
                        req.phone(),
                        req.ipAddress(),
                        req.userAgent(),
                        req.otpDeliveryChannel()
                );

        // Persist the session first so it can be referenced by the OTP code
        otpSessionRepo.save(otpSessionEntity);

        // Generate and persist the OTP code linked to the newly created session
        OtpCodeEntity otpCodeEntity =
                accountSetupVerificationHelper.createOtpEntity(
                        req.accountSetupEntity().getFacilityId(),
                        otpSessionEntity.getOtpSessionId()
                );

        otpCodeRepo.save(otpCodeEntity);

        // Link the session to its active OTP code so verification lookups can find the current code
        otpSessionEntity.setCurrentOtpCodeId(otpCodeEntity.getOtpCodeId());
        otpSessionRepo.save(otpSessionEntity);

        AccountSetupEntity entity = req.accountSetupEntity();

        // Update the account setup entity to track the latest session per channel
        if (req.otpDeliveryChannel().isMobileChannel()) {
            entity.setCurrentPhoneVerificationSessionId(otpSessionEntity.getOtpSessionId());
        } else if (req.otpDeliveryChannel() == OtpDeliveryChannel.EMAIL) {
            entity.setCurrentEmailVerificationSessionId(otpSessionEntity.getOtpSessionId());
        } else {
            // Guard against new channels being added without updating this linking logic
            throw new IllegalArgumentException("Unsupported OTP delivery channel: " + req.otpDeliveryChannel());
        }

        return new CreateOtpSessionRes(otpSessionEntity, otpCodeEntity);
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


    //#region DTOs

    /**
     * Internal request DTO carrying all data needed to create a new OTP session.
     *
     * @param accountSetupEntity The active account setup entity that owns this session.
     * @param otpDeliveryChannel The resolved channel through which the OTP will be delivered (EMAIL, SMS, WHATSAPP, etc.).
     * @param email              The target email address; non-null only when delivery channel is EMAIL.
     * @param phone              The target phone number; non-null only when delivery channel is a mobile channel.
     * @param ipAddress          The client IP address captured from the incoming request, used for audit logging.
     * @param userAgent          The client user-agent string captured from the incoming request, used for audit logging.
     */
    public record CrateOtpSessionReq(
            AccountSetupEntity accountSetupEntity,
            OtpDeliveryChannel otpDeliveryChannel,
            String email,
            String phone,
            String ipAddress,
            String userAgent
    ) {
    }

    /**
     * Internal response DTO returned after successfully creating an OTP session and its first code.
     *
     * @param otpSessionEntity The persisted OTP session entity; holds status, expiry, and channel metadata.
     * @param otpCodeEntity    The persisted OTP code entity; holds the actual code value and its own expiry.
     */
    public record CreateOtpSessionRes(
            OtpSessionEntity otpSessionEntity,
            OtpCodeEntity otpCodeEntity
    ) {
    }

    /**
     * Internal response DTO carrying the resolved OTP delivery target after identifier and channel negotiation.
     *
     * @param email              The resolved email address to send the OTP to; null when mode is PHONE.
     * @param phone              The resolved phone number to send the OTP to; null when mode is EMAIL.
     * @param otpDeliveryChannel The final delivery channel decided after applying facility config and user preference.
     */
    public record CreateOtpSessionTargetDataRes(
            String email,
            String phone,
            OtpDeliveryChannel otpDeliveryChannel
    ) {
    }

    //#endregion
}