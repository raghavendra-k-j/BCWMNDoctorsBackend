package sentia.aryamba.clinic_mgmt.modules.usermgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.modules.commons.services.StaffActorService;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.models.DoctorDetails;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.models.RoleBase;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.repos.StaffRepo;

import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffDetailHelper {

    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final StaffActorService staffActorService;
    private final RoleHelperService roleHelperService;

    // Builds the Raw Staff Details from StaffEntity without any associations
    public StaffDetails buildStaffDetailsRawFromEntity(StaffEntity staffEntity) {
        if (staffEntity == null) {
            return null;
        }
        StaffDetails details = new StaffDetails();
        details.setId(staffEntity.getId());
        details.setCode(staffEntity.getCode());
        details.setFacilityId(staffEntity.getFacilityId());
        details.setBranchId(staffEntity.getBranchId());
        details.setUid(staffEntity.getUid());
        details.setUsername(staffEntity.getUsername());
        details.setFirstName(staffEntity.getFirstName());
        details.setLastName(staffEntity.getLastName());
        details.setEmail(staffEntity.getEmail());
        details.setPhone(staffEntity.getPhone());
        details.setGender(staffEntity.getGender());
        details.setProfilePictureUrl(staffEntity.getProfilePictureUrl());
        details.setShowProfilePicture(staffEntity.getShowProfilePicture());
        details.setUserTacAccept(staffEntity.getUserTacAccept());
        details.setIsActive(staffEntity.getIsActive());
        details.setActivatedAt(staffEntity.getActivatedAt());
        details.setInactivatedAt(staffEntity.getInactivatedAt());
        details.setInactivatedReason(staffEntity.getInactivatedReason());
        details.setCreatedAt(staffEntity.getCreatedAt());
        details.setUpdatedAt(staffEntity.getUpdatedAt());
        return details;
    }

    // Builds the Raw Doctor Details from DoctorEntity without any associations
    public DoctorDetails buildDoctorDetailsRawFromEntity(DoctorEntity doctor) {
        if (doctor == null) {
            return null;
        }
        DoctorDetails details = new DoctorDetails();
        details.setSpeciality(doctor.getSpeciality());
        details.setQualification(doctor.getQualification());
        details.setRegistrationNo(doctor.getRegistrationNo());
        details.setRegistrationCertificateUrl(doctor.getRegistrationCertificateUrl());
        details.setCareerStartDate(doctor.getCareerStartDate());
        details.setJoinDate(doctor.getJoinDate());
        details.setYearsOfExperience(doctor.getYearsOfExperience());
        details.setDigitalSignatureUrl(doctor.getDigitalSignatureUrl());
        details.setCreatedAt(doctor.getCreatedAt());
        details.setUpdatedAt(doctor.getUpdatedAt());
        return details;
    }

    // Builds the complete Staff Details from Staff ID with all associations
    public StaffDetails buildStaffDetailsFromId(Long staffId) {
        if (staffId == null) {
            return null;
        }
        StaffEntity staffEntity = staffRepo.findById(staffId).orElse(null);
        return assembleFullDetails(staffEntity);
    }

    public StaffDetails buildScopedStaffDetails(Long facilityId, Long branchId, Long staffId) {
        if (facilityId == null || branchId == null || staffId == null) {
            return null;
        }
        StaffEntity staffEntity = staffRepo.findByFacilityIdAndBranchIdAndId(facilityId, branchId, staffId).orElse(null);
        return assembleFullDetails(staffEntity);
    }

    /**
     * Centralized assembly logic to keep things DRY.
     * - Builds raw staff details
     * - Resolves role
     * - Optionally loads doctor details if role is a doctor
     * - Hydrates creator/updater actors for staff and doctor
     */
    private StaffDetails assembleFullDetails(StaffEntity staffEntity) {
        if (staffEntity == null) {
            return null;
        }

        // Build base staff details
        StaffDetails details = buildStaffDetailsRawFromEntity(staffEntity);

        // Role
        RoleBase role = roleHelperService.requireRoleById(staffEntity.getRoleId());
        details.setRole(role);

        // Collect actor ids
        Set<Long> actorIds = new HashSet<>();
        actorIds.add(staffEntity.getCreatedById());
        actorIds.add(staffEntity.getUpdatedById());

        // Doctor association if applicable
        DoctorEntity doctor = null;
        if (role.getType().isDoctor()) {
            doctor = doctorRepo.findById(staffEntity.getId()).orElse(null);
            if (doctor == null) {
                throw new DataInConsistentException("Doctor role assigned but DoctorEntity not found for Staff ID: " + staffEntity.getId());
            }
            actorIds.add(doctor.getCreatedById());
            actorIds.add(doctor.getUpdatedById());
        }

        // Filter nulls
        actorIds = actorIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());

        // Fetch actors in one shot
        Map<Long, StaffActor> actorMap = staffActorService.findAllByIds(actorIds);

        // Set staff creator/updater
        if (staffEntity.getCreatedById() != null) {
            details.setCreator(actorMap.get(staffEntity.getCreatedById()));
        }
        if (staffEntity.getUpdatedById() != null) {
            details.setUpdater(actorMap.get(staffEntity.getUpdatedById()));
        }

        // Set doctor details (with creator/updater) if present
        if (doctor != null) {
            DoctorDetails doctorDetails = buildDoctorDetailsRawFromEntity(doctor);
            doctorDetails.setCreator(actorMap.get(doctor.getCreatedById()));
            doctorDetails.setUpdater(actorMap.get(doctor.getUpdatedById()));
            details.setDoctorDetails(doctorDetails);
        }

        return details;
    }
}