package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.services.ConsentAcceptanceService;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.services.PasswordChangeRequirementService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RolePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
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
    private final DoctorRepo doctorRepo;
    private final ConsentAcceptanceService consentAcceptanceService;
    private final PasswordChangeRequirementService passwordChangeRequirementService;


    //#region Session User Builders

    /**
     * Builds the {@link StaffSessionUser} DTO for the login response.
     * Fetches the role from the database.
     */
    public StaffSessionUser buildStaffSessionUser(StaffEntity staff) {
        RoleEntity role = roleRepo.findById(staff.getRoleId()).orElseThrow(() -> new DataIntegrityException("Role id " + staff.getRoleId() + " not found for staff id " + staff.getStaffId()));
        return buildStaffSessionUser(staff, role);
    }

    /**
     * Builds the {@link StaffSessionUser} DTO for the login response.
     * Uses the provided role to avoid an extra database query.
     */
    public StaffSessionUser buildStaffSessionUser(StaffEntity staff, RoleEntity role) {
        RoleBase roleBase = new RoleBase(role.getRoleId(), role.getType(), role.getIsDefault(), role.getName());

        // Fetch permissions
        List<RolePermissionEntity> perms = rolePermissionRepo.findByRoleId(role.getRoleId());
        List<String> permIds = perms.stream().map(RolePermissionEntity::getPermissionId).collect(Collectors.toList());

        // Build session user
        StaffSessionRole staffSessionRole = new StaffSessionRole(roleBase, permIds, role.getIsSuperAdmin());
        StaffSessionUser user = new StaffSessionUser();
        user.setStaffId(staff.getStaffId());
        user.setUserType(UserType.STAFF);
        user.setSalutation(staff.getSalutation());
        user.setFirstName(staff.getFirstName());
        user.setLastName(staff.getLastName());
        user.setEmail(staff.getEmail());
        user.setPhone(staff.getPhone());
        user.setProfilePictureUrl(staff.getProfilePictureUrl());

        // Fetch consent acceptance details
        ConsentAcceptance consentAcceptance = consentAcceptanceService.getConsentAcceptanceForStaff(staff.getStaffId());
        user.setConsentAcceptance(consentAcceptance);

        // Update Password Change Requirement
        PasswordChangeRequirement passwordChangeRequirement = passwordChangeRequirementService.getPasswordChangeRequirementForStaff(staff.getStaffId());
        user.setPasswordChangeRequirement(passwordChangeRequirement);

        // Check if doctor and set doctor profile completion status
        if (RoleType.DOCTOR.equals(role.getType())) {
            Boolean doctorProfileCompleted = doctorRepo.findByStaffId(staff.getStaffId())
                    .map(doctor -> Boolean.TRUE.equals(doctor.getDoctorProfileCompleted()))
                    .orElseThrow(() -> new DataIntegrityException("Doctor entity not found for staff id: " + staff.getStaffId()));
            user.setDoctorProfileCompleted(doctorProfileCompleted);
        }

        // Safely convert Boolean to primitive/non-null boolean using Boolean.TRUE.equals()
        user.setIsEmailVerified(Boolean.TRUE.equals(staff.getIsEmailVerified()));
        user.setIsPhoneVerified(Boolean.TRUE.equals(staff.getIsPhoneVerified()));
        user.setAccountSetupCompleted(Boolean.TRUE.equals(staff.getAccountSetupCompleted()));
        user.setOnboardingCompleted(Boolean.TRUE.equals(staff.getOnboardingCompleted()));

        user.setSessionRole(staffSessionRole);
        return user;
    }

    /**
     * Builds the {@link PatientSessionUser} DTO for the login response.
     */
    public PatientSessionUser buildPatientSessionUser(PatientEntity patient) {
        PatientSessionUser user = new PatientSessionUser();
        user.setPatientId(patient.getPatientId());
        user.setUserType(UserType.PATIENT);
        user.setSalutation(patient.getSalutation());
        user.setName(patient.getName());
        user.setEmail(patient.getEmail());
        user.setPhone(patient.getPhone());

        user.setProfilePictureUrl(patient.getProfilePictureUrl());

        // Fetch consent acceptance details
        ConsentAcceptance consentAcceptance = consentAcceptanceService.getConsentAcceptanceForPatient(patient.getPatientId());
        user.setConsentAcceptance(consentAcceptance);

        // Update Password Change Requirement
        PasswordChangeRequirement passwordChangeRequirement = passwordChangeRequirementService.getPasswordChangeRequirementForPatient(patient.getPatientId());
        user.setPasswordChangeRequirement(passwordChangeRequirement);

        // Safely convert Boolean to primitive/non-null boolean using Boolean.TRUE.equals()
        user.setIsPhoneVerified(Boolean.TRUE.equals(patient.getIsPhoneVerified()));
        user.setIsEmailVerified(Boolean.TRUE.equals(patient.getIsEmailVerified()));
        user.setAccountSetupCompleted(Boolean.TRUE.equals(patient.getAccountSetupCompleted()));
        user.setOnboardingCompleted(Boolean.TRUE.equals(patient.getOnboardingCompleted()));

        return user;
    }
    //#endregion


    //#region Current Actor Builders

    /**
     * Builds the {@link CurrentStaff} actor for the current request.
     * Code Review: COMPLETED
     */
    public CurrentStaff buildCurrentStaff(StaffEntity staff, RoleEntity role) {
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
        cs.setRoleType(role.getType());
        cs.setSuperAdmin(role.getIsSuperAdmin());
        return cs;
    }

    /**
     * Builds the {@link CurrentPatient} actor for the current request.
     */
    public CurrentPatient buildCurrentPatient(PatientEntity patient) {
        CurrentPatient cp = new CurrentPatient();
        cp.setType(UserType.PATIENT);
        cp.setFacilityId(patient.getFacilityId());
        cp.setPatientId(patient.getPatientId());
        cp.setName(patient.getName());
        cp.setPhone(patient.getPhone());
        cp.setEmail(patient.getEmail());
        return cp;
    }
    //#endregion


}
