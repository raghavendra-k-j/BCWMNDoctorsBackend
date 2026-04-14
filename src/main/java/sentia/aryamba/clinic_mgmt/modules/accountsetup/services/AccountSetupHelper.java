package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.utils.IdentifierUtil;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupUserInactiveException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupUserNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.InvalidIdentifierException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupUserFetchResDto;
import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

/**
 * Shared account-setup helper for user lookup and a few cross-flow checks.
 * This class intentionally stays small so the endpoint services keep ownership of
 * step progression while common fetch logic stays in one place.
 */
@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupHelper {

    private final PatientRepo patientRepo;
    private final StaffRepo staffRepo;

    /**
     * Resolves a staff or patient account by identifier for account setup.
     * The identifier must already belong to an active user in the same facility.
     *
     * @return the resolved user together with the identifier type that matched
     */
    public AccountSetupUserFetchResDto fetchActiveUserByIdentifier(
            @NotNull Long facilityId,
            @NotNull UserType userType,
            @NotBlank String identifier
    ) {
        IdentifierType idType = IdentifierUtil.getIdentifierType(identifier);

        if (idType != IdentifierType.EMAIL && idType != IdentifierType.PHONE) {
            throw new InvalidIdentifierException(identifier);
        }

        UserEntity userEntity = switch (userType) {
            case STAFF -> idType == IdentifierType.EMAIL
                    ? staffRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, identifier).orElse(null)
                    : staffRepo.findFirstByFacilityIdAndPhone(facilityId, identifier).orElse(null);
            case PATIENT -> idType == IdentifierType.EMAIL
                    ? patientRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, identifier).orElse(null)
                    : patientRepo.findFirstByFacilityIdAndPhone(facilityId, identifier).orElse(null);
        };

        if (userEntity == null) throw new AccountSetupUserNotFoundException(userType, identifier);
        if (!Boolean.TRUE.equals(userEntity.getIsActive())) throw new AccountSetupUserInactiveException();
        return new AccountSetupUserFetchResDto(idType, userEntity);
    }

    /**
     * Returns whether the real user account has already finished account setup.
     */
    public boolean isAccountSetupCompletedForUser(UserEntity userEntity) {
        return Boolean.TRUE.equals(userEntity.getAccountSetupCompleted());
    }

    /**
     * Computes the doctor-profile completion flag from the persisted doctor fields.
     * Staff upsert logic uses this to keep doctor-profile state in sync with source data.
     *
     * @param doctorEntity the doctor record to inspect
     * @return {@code true} when every required doctor-profile value is already present
     */
    public boolean computeDoctorProfileSetupStatusBasedOnValues(@NotNull DoctorEntity doctorEntity) {
        boolean qualification = StringUtils.isNotBlank(doctorEntity.getQualification());
        boolean speciality = StringUtils.isNotBlank(doctorEntity.getSpeciality());
        boolean registrationNumber = StringUtils.isNotBlank(doctorEntity.getRegistrationNo());
        boolean certificate = StringUtils.isNotBlank(doctorEntity.getRegistrationCertificateUrl());
        boolean digitalSignature = StringUtils.isNotBlank(doctorEntity.getDigitalSignatureUrl());
        return qualification && speciality && registrationNumber && certificate && digitalSignature;
    }

}
