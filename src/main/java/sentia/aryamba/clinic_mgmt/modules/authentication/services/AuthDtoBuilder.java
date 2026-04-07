package sentia.aryamba.clinic_mgmt.modules.authentication.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.LoginRes;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.PatientSessionUser;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.StaffSessionUser;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.AuthToken;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentPatient;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.models.StaffSessionRole;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RolePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RolePermissionRepo;

import java.util.List;

/**
 * Builder service for authentication response DTOs.
 * <p>
 * Wraps SessionUserService and AuthTokenService to provide a clean API
 * for building LoginRes, SessionUser and AuthToken objects.
 * Code Review: DONE
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AuthDtoBuilder {

    private final AuthTokenService authTokenService;
    private final RolePermissionRepo rolePermissionRepo;

    //#region Login Response

    /**
     * Builds LoginRes containing session user details and auth token for both staff and patient users.
     * Code Review: DONE
     */
    public LoginRes buildLoginRes(
            @NotNull UserEntity userEntity,
            RoleEntity roleEntity,
            @NotNull LoginSessionEntity loginSessionEntity
    ) {
        if (UserType.STAFF.equals(userEntity.getUserType())) {
            if (roleEntity == null) {
                throw new IllegalArgumentException("Role entity cannot be null for staff user");
            }
            StaffSessionUser sessionUser = buildStaffSessionUser((StaffEntity) userEntity, roleEntity);
            AuthToken authToken = authTokenService.generateToken(userEntity, loginSessionEntity);
            return new LoginRes(sessionUser, authToken);
        } else if (UserType.PATIENT.equals(userEntity.getUserType())) {
            PatientSessionUser sessionUser = buildPatientSessionUser((PatientEntity) userEntity);
            AuthToken authToken = authTokenService.generateToken(userEntity, loginSessionEntity);
            return new LoginRes(sessionUser, authToken);
        } else {
            throw new IllegalArgumentException("Unsupported user type: " + userEntity.getUserType());
        }
    }
    //#endregion

    //#region Build Staff Session User

    /**
     * Builds staff session user DTO from staff entity and role entity.
     * Code Review: DONE
     */
    StaffSessionUser buildStaffSessionUser(@NotNull StaffEntity staffEntity, @NotNull RoleEntity roleEntity) {
        StaffSessionUser sessionUser = new StaffSessionUser();
        sessionUser.setStaffId(staffEntity.getStaffId());
        sessionUser.setSalutation(staffEntity.getSalutation());
        sessionUser.setFirstName(staffEntity.getFirstName());
        sessionUser.setLastName(staffEntity.getLastName());
        sessionUser.setEmail(staffEntity.getEmail());
        sessionUser.setPhone(staffEntity.getPhone());
        sessionUser.setProfilePictureUrl(staffEntity.getProfilePictureUrl());
        sessionUser.setConsentAccepted(Boolean.TRUE.equals(staffEntity.getConsentAccepted()));
        sessionUser.setIsPhoneVerified(Boolean.TRUE.equals(staffEntity.getIsPhoneVerified()));
        sessionUser.setIsEmailVerified(Boolean.TRUE.equals(staffEntity.getIsEmailVerified()));
        sessionUser.setAccountSetupCompleted(Boolean.TRUE.equals(staffEntity.getAccountSetupCompleted()));
        sessionUser.setSessionRole(buildStaffSessionRole(roleEntity));
        return sessionUser;
    }

    /**
     * Builds staff session role with assigned permissions.
     * Code Review: DONE
     */
    StaffSessionRole buildStaffSessionRole(@NotNull RoleEntity roleEntity) {
        RoleBase roleBase = new RoleBase();
        roleBase.setRoleId(roleEntity.getRoleId());
        roleBase.setType(roleEntity.getType());
        roleBase.setIsDefault(roleEntity.getIsDefault());
        roleBase.setIsSuperAdmin(roleEntity.getIsSuperAdmin());
        roleBase.setName(roleEntity.getName());

        List<String> assignedPermissions = rolePermissionRepo.findByRoleId(roleEntity.getRoleId())
                .stream()
                .map(RolePermissionEntity::getPermissionId)
                .toList();

        return new StaffSessionRole(roleBase, assignedPermissions, roleEntity.getIsSuperAdmin());
    }
    //#endregion

    //#region Build Patient Session User

    /**
     * Builds patient session user DTO from patient entity.
     * Code Review: DONE
     */
    PatientSessionUser buildPatientSessionUser(PatientEntity patientEntity) {
        PatientSessionUser sessionUser = new PatientSessionUser();
        sessionUser.setPatientId(patientEntity.getPatientId());
        sessionUser.setSalutation(patientEntity.getSalutation());
        sessionUser.setName(patientEntity.getName());
        sessionUser.setEmail(patientEntity.getEmail());
        sessionUser.setPhone(patientEntity.getPhone());
        sessionUser.setProfilePictureUrl(patientEntity.getProfilePictureUrl());
        sessionUser.setConsentAccepted(Boolean.TRUE.equals(patientEntity.getConsentAccepted()));
        sessionUser.setIsPhoneVerified(Boolean.TRUE.equals(patientEntity.getIsPhoneVerified()));
        sessionUser.setIsEmailVerified(Boolean.TRUE.equals(patientEntity.getIsEmailVerified()));
        sessionUser.setAccountSetupCompleted(Boolean.TRUE.equals(patientEntity.getAccountSetupCompleted()));
        return sessionUser;
    }
    //#endregion

    //#region Build Current User Actors

    /**
     * Builds the {@link CurrentStaff} actor for the current request.
     * Code Review: COMPLETED
     */
    public CurrentStaff buildCurrentStaff(@NotNull StaffEntity staff, @NotNull RoleEntity role) {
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
    public CurrentPatient buildCurrentPatient(@NotNull PatientEntity patient) {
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
