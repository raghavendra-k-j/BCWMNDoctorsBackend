package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.DoctorDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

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

    public StaffDetails buildStaffDetailsRawFromEntity(StaffEntity staffEntity) {
        if (staffEntity == null) {
            return null;
        }

        StaffDetails details = new StaffDetails();

        details.setStaffId(staffEntity.getStaffId());
        details.setStaffCode(staffEntity.getStaffCode());
        details.setFacilityId(staffEntity.getFacilityId());
        details.setBranchId(staffEntity.getBranchId());

        details.setUsername(staffEntity.getUsername());

        details.setFirstName(staffEntity.getFirstName());
        details.setLastName(staffEntity.getLastName());
        details.setEmail(staffEntity.getEmail());
        details.setPhone(staffEntity.getPhone());
        details.setGender(staffEntity.getGender());

        details.setProfilePictureUrl(staffEntity.getProfilePictureUrl());
        details.setShowProfilePicture(staffEntity.getShowProfilePicture());

        details.setTacAccept(staffEntity.getTacAccept());
        details.setTacAcceptedAt(staffEntity.getTacAcceptedAt());

        details.setIsActive(staffEntity.getIsActive());
        details.setInactivatedAt(staffEntity.getInactivatedAt());
        details.setInactivatedReason(staffEntity.getInactivatedReason());

        details.setCreatedAt(staffEntity.getCreatedAt());
        details.setUpdatedAt(staffEntity.getUpdatedAt());

        return details;
    }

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
        details.setYearsOfExperience(doctor.getYearsOfExperience());
        details.setDigitalSignatureUrl(doctor.getDigitalSignatureUrl());
        return details;
    }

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
        StaffEntity staffEntity = staffRepo.findByFacilityIdAndBranchIdAndStaffId(facilityId, branchId, staffId).orElse(null);
        return assembleFullDetails(staffEntity);
    }

    private StaffDetails assembleFullDetails(StaffEntity staffEntity) {
        if (staffEntity == null) {
            return null;
        }

        StaffDetails details = buildStaffDetailsRawFromEntity(staffEntity);

        RoleBase role = roleHelperService.requireRoleById(staffEntity.getRoleId());
        details.setRole(role);

        Set<Long> actorIds = new HashSet<>();
        if (staffEntity.getCreatedBy() != null) actorIds.add(staffEntity.getCreatedBy());
        if (staffEntity.getUpdatedBy() != null) actorIds.add(staffEntity.getUpdatedBy());

        DoctorEntity doctor = null;
        if (role != null && role.getType() != null && role.getType().isDoctor()) {
            doctor = doctorRepo.findByStaffId(staffEntity.getStaffId()).orElse(null);
            if (doctor == null) {
                throw new DataInConsistentException("Doctor role assigned but DoctorEntity not found for Staff ID: " + staffEntity.getStaffId());
            }
            if (doctor.getCreatedBy() != null) actorIds.add(doctor.getCreatedBy());
            if (doctor.getUpdatedBy() != null) actorIds.add(doctor.getUpdatedBy());
        }

        actorIds = actorIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());

        Map<Long, StaffActor> actorMap = staffActorService.findAllByIds(actorIds);

        if (staffEntity.getCreatedBy() != null) {
            details.setCreator(actorMap.get(staffEntity.getCreatedBy()));
        }
        if (staffEntity.getUpdatedBy() != null) {
            details.setUpdater(actorMap.get(staffEntity.getUpdatedBy()));
        }

        if (doctor != null) {
            DoctorDetails doctorDetails = buildDoctorDetailsRawFromEntity(doctor);
            details.setDoctorDetails(doctorDetails);
        }

        return details;
    }
}
