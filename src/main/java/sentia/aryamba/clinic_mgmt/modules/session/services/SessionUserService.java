package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RolePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RolePermissionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;

import java.util.List;
import java.util.stream.Collectors;


/**
 * Responsible for building session user DTOs and current user actors.
 */
@Service
@RequiredArgsConstructor
public class SessionUserService {

    private final RoleRepo roleRepo;
    private final RolePermissionRepo rolePermissionRepo;


    /**
     * Builds the {@link StaffSessionUser} DTO for the login response.
     * Fetches the role from the database.
     */
    public StaffSessionUser buildStaffSessionUser(StaffEntity staff) {
        RoleEntity role = roleRepo.findById(staff.getRoleId())
                .orElseThrow(() -> new DataInConsistentException("Role id " + staff.getRoleId() + " not found for staff id " + staff.getStaffId()));
        return buildStaffSessionUser(staff, role);
    }

    /**
     * Builds the {@link StaffSessionUser} DTO for the login response.
     * Uses the provided role to avoid an extra database query.
     */
    @SuppressWarnings("ExtractMethodRecommender")
    public StaffSessionUser buildStaffSessionUser(StaffEntity staff, RoleEntity role) {
        RoleBase roleBase = new RoleBase(role.getRoleId(), role.getType(), role.getIsDefault(), role.getName());

        // Fetch permissions
        List<RolePermissionEntity> perms = rolePermissionRepo.findByRoleId(role.getRoleId());
        List<String> permIds = perms.stream().map(RolePermissionEntity::getPermissionId).collect(Collectors.toList());

        // Build session user
        StaffSessionRole staffSessionRole = new StaffSessionRole(roleBase, permIds);
        StaffSessionUser user = new StaffSessionUser();
        user.setId(staff.getStaffId());
        user.setUserType(UserType.STAFF);
        user.setFirstName(staff.getFirstName());
        user.setLastName(staff.getLastName());
        user.setEmail(staff.getEmail());
        user.setPhone(staff.getPhone());
        user.setProfilePictureUrl(staff.getProfilePictureUrl());
        user.setSessionRole(staffSessionRole);
        user.setIsEmailVerified(staff.getIsEmailVerified());
        user.setIsPhoneVerified(staff.getIsPhoneVerified());
        return user;
    }

    /**
     * Builds the {@link PatientSessionUser} DTO for the login response.
     */
    public PatientSessionUser buildPatientSessionUser(PatientEntity patient) {
        PatientSessionUser user = new PatientSessionUser();
        user.setId(patient.getPatientId());
        user.setUserType(UserType.PATIENT);
        user.setName(patient.getName());
        user.setEmail(patient.getEmail());
        user.setPhone(patient.getPhone());
        user.setProfilePictureUrl(patient.getProfilePictureUrl());
        user.setIsEmailVerified(patient.getIsEmailVerified());
        user.setIsPhoneVerified(patient.getIsPhoneVerified());
        return user;
    }

    /**
     * Builds the {@link CurrentStaff} actor for the current request.
     */
    public CurrentStaff buildCurrentStaff(StaffEntity staff) {
        CurrentStaff cs = new CurrentStaff();
        cs.setType(UserType.STAFF);
        cs.setFacilityId(staff.getFacilityId());
        cs.setBranchId(staff.getBranchId());
        cs.setId(staff.getStaffId());
        cs.setEmail(staff.getEmail());
        cs.setFirstName(staff.getFirstName());
        cs.setLastName(staff.getLastName());
        cs.setPhone(staff.getPhone());
        cs.setRoleId(staff.getRoleId());
        return cs;
    }

    /**
     * Builds the {@link CurrentPatient} actor for the current request.
     */
    public CurrentPatient buildCurrentPatient(PatientEntity patient) {
        CurrentPatient cp = new CurrentPatient();
        cp.setType(UserType.PATIENT);
        cp.setFacilityId(patient.getFacilityId());
        cp.setId(patient.getPatientId());
        cp.setName(patient.getName());
        cp.setPhone(patient.getPhone());
        cp.setEmail(patient.getEmail());
        return cp;
    }
}
