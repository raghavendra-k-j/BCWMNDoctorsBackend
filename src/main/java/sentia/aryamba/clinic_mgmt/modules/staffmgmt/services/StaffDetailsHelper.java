package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.DoctorProfileSetupState;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.EmailVerificationState;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.PhoneVerificationState;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.DoctorDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Validated
public class StaffDetailsHelper {

    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final StaffActorService staffActorService;
    private final RoleHelperService roleHelperService;

    //#region Build Raw Details from Entity
    private StaffDetails buildStaffDetailsRawFromEntity(StaffEntity staffEntity) {
        if (staffEntity == null) {
            return null;
        }

        StaffDetails details = new StaffDetails();

        // Ids
        details.setStaffId(staffEntity.getStaffId());
        details.setFacilityId(staffEntity.getFacilityId());

        // Personal Info
        details.setSalutation(staffEntity.getSalutation());
        details.setFirstName(staffEntity.getFirstName());
        details.setLastName(staffEntity.getLastName());
        details.setUsername(staffEntity.getUsername());
        details.setEmail(staffEntity.getEmail());
        details.setPhone(staffEntity.getPhone());
        details.setGender(staffEntity.getGender());

        // Profile Picture
        details.setProfilePictureUrl(staffEntity.getProfilePictureUrl());
        details.setShowProfilePicture(staffEntity.getShowProfilePicture());

        // Status
        details.setIsActive(staffEntity.getIsActive());
        details.setAccountSetupCompleted(staffEntity.getAccountSetupCompleted());
        details.setEmailVerification(buildEmailVerificationState(staffEntity));
        details.setPhoneVerification(buildPhoneVerificationState(staffEntity));
        details.setInactivatedAt(staffEntity.getInactivatedAt());
        details.setInactivatedReason(staffEntity.getInactivatedReason());

        // Audit
        details.setCreatedAt(staffEntity.getCreatedAt());
        details.setUpdatedAt(staffEntity.getUpdatedAt());

        return details;
    }

    /**
     * Builds DoctorDetails from DoctorEntity
     * Code Review: COMPLETED
     *
     * @param doctorEntity the {@link DoctorEntity}
     * @return {@link DoctorDetails} with fields mapped from the entity
     */
    public DoctorDetails buildDoctorDetailsRawFromEntity(@NotNull DoctorEntity doctorEntity) {
        DoctorDetails details = new DoctorDetails();
        details.setStaffId(doctorEntity.getStaffId());
        details.setSpeciality(doctorEntity.getSpeciality());
        details.setQualification(doctorEntity.getQualification());
        details.setRegistrationNo(doctorEntity.getRegistrationNo());
        details.setRegistrationCertificateUrl(doctorEntity.getRegistrationCertificateUrl());
        details.setCareerStartDate(doctorEntity.getCareerStartDate());
        details.setYearsOfExperience(doctorEntity.getYearsOfExperience());
        details.setDigitalSignatureUrl(doctorEntity.getDigitalSignatureUrl());
        return details;
    }
    //#endregion


    // Build StaffDetails from staffId
    public StaffDetails buildStaffDetailsFromId(Long staffId) {
        if (staffId == null) {
            return null;
        }
        StaffEntity staffEntity = staffRepo.findById(staffId).orElse(null);
        return buildStaffDetailsFromEntity(staffEntity);
    }

    public StaffDetails buildStaffDetailsFromEntity(StaffEntity staffEntity) {
        if (staffEntity == null) {
            return null;
        }

        // Build Base StaffDetails
        StaffDetails details = buildStaffDetailsRawFromEntity(staffEntity);

        // Fetch Role
        RoleBase role = roleHelperService.requireRoleBaseById(staffEntity.getRoleId());
        details.setRole(role);

        // Fetch DoctorEntity if role is Doctor
        DoctorEntity doctorEntity = null;
        if (role.getType().isDoctor()) {
            doctorEntity = doctorRepo.findByStaffId(staffEntity.getStaffId()).orElse(null);
            if (doctorEntity == null) {
                throw new DataIntegrityException("Doctor role assigned but DoctorEntity not found for Staff ID: " + staffEntity.getStaffId());
            }
        }

        // Audit Info
        Map<Long, StaffActor> actorsMap = staffActorService
                .findAllByIds(Stream.of(staffEntity.getCreatedBy(), staffEntity.getUpdatedBy())
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()));
        StaffActor creator = staffEntity.getCreatedBy() != null ? actorsMap.get(staffEntity.getCreatedBy()) : null;
        StaffActor updater = staffEntity.getUpdatedBy() != null ? actorsMap.get(staffEntity.getUpdatedBy()) : null;
        details.setCreatedAt(staffEntity.getCreatedAt());
        details.setCreator(creator);
        details.setUpdatedAt(staffEntity.getUpdatedAt());
        details.setUpdater(updater);

        // Build Doctor Details if applicable
        if (doctorEntity != null) {
            DoctorDetails doctorDetails = buildDoctorDetailsRawFromEntity(doctorEntity);
            details.setDoctorDetails(doctorDetails);
            details.setDoctorProfileSetup(buildDoctorProfileSetupState(doctorEntity));
        }

        return details;
    }

    private EmailVerificationState buildEmailVerificationState(StaffEntity staffEntity) {
        EmailVerificationState state = new EmailVerificationState();
        state.setEmail(staffEntity.getEmail());
        state.setIsVerified(Boolean.TRUE.equals(staffEntity.getIsEmailVerified()));
        state.setIsSkipped(staffEntity.getEmailVerificationSkippedAt() != null);
        state.setSkippedAt(staffEntity.getEmailVerificationSkippedAt());
        return state;
    }

    private PhoneVerificationState buildPhoneVerificationState(StaffEntity staffEntity) {
        PhoneVerificationState state = new PhoneVerificationState();
        state.setPhone(staffEntity.getPhone());
        state.setIsVerified(Boolean.TRUE.equals(staffEntity.getIsPhoneVerified()));
        state.setIsSkipped(staffEntity.getPhoneVerificationSkippedAt() != null);
        state.setSkippedAt(staffEntity.getPhoneVerificationSkippedAt());
        return state;
    }

    private DoctorProfileSetupState buildDoctorProfileSetupState(DoctorEntity doctorEntity) {
        DoctorProfileSetupState state = new DoctorProfileSetupState();
        state.setIsCompleted(Boolean.TRUE.equals(doctorEntity.getDoctorProfileCompleted()));
        state.setIsSkipped(doctorEntity.getDoctorProfileSetupSkippedAt() != null);
        state.setSkippedAt(doctorEntity.getDoctorProfileSetupSkippedAt());
        return state;
    }
}
