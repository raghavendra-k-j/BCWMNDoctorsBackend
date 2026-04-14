package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.utils.IdentifierUtil;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.IdentifierAlreadyInUseException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.IdentifierEditNotAllowedException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.InvalidVerificationIdentifierException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;
import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

/**
 * Encapsulates secondary verification identifier rules so OTP init can stay
 * focused on session creation and delivery concerns.
 */
@Service
@Validated
public class AccountSetupVerificationIdentifierPolicyService {

    private final AccountSetupConfigHelper accountSetupConfigHelper;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;

    public AccountSetupVerificationIdentifierPolicyService(
            AccountSetupConfigHelper accountSetupConfigHelper,
            StaffRepo staffRepo,
            PatientRepo patientRepo
    ) {
        this.accountSetupConfigHelper = accountSetupConfigHelper;
        this.staffRepo = staffRepo;
        this.patientRepo = patientRepo;
    }

    /**
     * Returns whether the current verification step may edit the identifier.
     */
    public boolean canEditIdentifier(
            AccountSetupEntity entity,
            AccountSetupStep step,
            VerificationMode mode
    ) {
        if (!AccountSetupStep.SECONDARY_VERIFICATION.equals(step)) {
            return false;
        }

        String storedIdentifier = getStoredIdentifier(entity, mode);
        if (StringUtils.isBlank(storedIdentifier)) {
            return true;
        }

        return switch (entity.getUserType()) {
            case STAFF -> VerificationMode.EMAIL.equals(mode)
                    ? accountSetupConfigHelper.getStaffSecondaryEmailEditAllowed(entity.getFacilityId())
                    : accountSetupConfigHelper.getStaffSecondaryPhoneEditAllowed(entity.getFacilityId());
            case PATIENT -> VerificationMode.EMAIL.equals(mode)
                    ? accountSetupConfigHelper.getPatientSecondaryEmailEditAllowed(entity.getFacilityId())
                    : accountSetupConfigHelper.getPatientSecondaryPhoneEditAllowed(entity.getFacilityId());
        };
    }

    /**
     * Resolves the effective identifier to use for OTP initiation and validates
     * tenant edit policy plus facility-level uniqueness.
     */
    public String resolveIdentifierForVerificationInit(
            AccountSetupEntity entity,
            AccountSetupStep step,
            VerificationMode mode,
            String requestedIdentifier
    ) {
        String storedIdentifier = getStoredIdentifier(entity, mode);

        if (AccountSetupStep.PRIMARY_VERIFICATION.equals(step)) {
            return storedIdentifier;
        }

        if (StringUtils.isBlank(requestedIdentifier)) {
            return storedIdentifier;
        }

        validateIdentifierMatchesMode(requestedIdentifier, mode);

        boolean identifierChanged = !isSameIdentifier(storedIdentifier, requestedIdentifier, mode);
        if (identifierChanged && StringUtils.isNotBlank(storedIdentifier) && !canEditIdentifier(entity, step, mode)) {
            throw new IdentifierEditNotAllowedException(mode);
        }

        if (identifierChanged) {
            validateIdentifierAvailability(entity, mode, requestedIdentifier);
        }

        return requestedIdentifier;
    }

    /**
     * Reuses the same facility-level uniqueness rules before account-setup data
     * is copied onto the final staff or patient record.
     */
    public void validateIdentifierAvailabilityForCompletion(
            AccountSetupEntity entity,
            VerificationMode mode,
            String identifier
    ) {
        if (StringUtils.isBlank(identifier)) {
            return;
        }

        validateIdentifierMatchesMode(identifier, mode);
        validateIdentifierAvailability(entity, mode, identifier);
    }

    private void validateIdentifierMatchesMode(String identifier, VerificationMode mode) {
        IdentifierType identifierType = IdentifierUtil.getIdentifierType(identifier);
        boolean matchesExpectedType = VerificationMode.EMAIL.equals(mode)
                ? IdentifierType.EMAIL.equals(identifierType)
                : IdentifierType.PHONE.equals(identifierType);

        if (!matchesExpectedType) {
            throw new InvalidVerificationIdentifierException(mode);
        }
    }

    private void validateIdentifierAvailability(
            AccountSetupEntity entity,
            VerificationMode mode,
            String identifier
    ) {
        boolean alreadyInUse = switch (entity.getUserType()) {
            case STAFF -> isStaffIdentifierAlreadyInUse(entity, mode, identifier);
            case PATIENT -> isPatientIdentifierAlreadyInUse(entity, mode, identifier);
        };

        if (alreadyInUse) {
            throw new IdentifierAlreadyInUseException(mode);
        }
    }

    private boolean isStaffIdentifierAlreadyInUse(
            AccountSetupEntity entity,
            VerificationMode mode,
            String identifier
    ) {
        Long staffId = Long.valueOf(entity.getUserId());

        if (VerificationMode.EMAIL.equals(mode)) {
            return staffRepo.findFirstByFacilityIdAndEmailIgnoreCase(entity.getFacilityId(), identifier)
                    .map(StaffEntity::getStaffId)
                    .filter(existingStaffId -> !existingStaffId.equals(staffId))
                    .isPresent();
        }

        return staffRepo.findFirstByFacilityIdAndPhone(entity.getFacilityId(), identifier)
                .map(StaffEntity::getStaffId)
                .filter(existingStaffId -> !existingStaffId.equals(staffId))
                .isPresent();
    }

    private boolean isPatientIdentifierAlreadyInUse(
            AccountSetupEntity entity,
            VerificationMode mode,
            String identifier
    ) {
        String patientId = entity.getUserId();

        if (VerificationMode.EMAIL.equals(mode)) {
            return patientRepo.findFirstByFacilityIdAndEmailIgnoreCase(entity.getFacilityId(), identifier)
                    .map(PatientEntity::getPatientId)
                    .filter(existingPatientId -> !existingPatientId.equals(patientId))
                    .isPresent();
        }

        return patientRepo.findFirstByFacilityIdAndPhone(entity.getFacilityId(), identifier)
                .map(PatientEntity::getPatientId)
                .filter(existingPatientId -> !existingPatientId.equals(patientId))
                .isPresent();
    }

    private String getStoredIdentifier(AccountSetupEntity entity, VerificationMode mode) {
        return VerificationMode.EMAIL.equals(mode) ? entity.getEmail() : entity.getPhone();
    }

    private boolean isSameIdentifier(String left, String right, VerificationMode mode) {
        if (StringUtils.isBlank(left) || StringUtils.isBlank(right)) {
            return StringUtils.equals(left, right);
        }

        return VerificationMode.EMAIL.equals(mode)
                ? left.equalsIgnoreCase(right)
                : left.equals(right);
    }
}
