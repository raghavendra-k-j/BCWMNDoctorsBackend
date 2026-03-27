package sentia.aryamba.clinic_mgmt.modules.authentication.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.LoginRes;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.PatientSessionUser;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.StaffSessionUser;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenEntity;
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenService;

/**
 * Handles token-based authentication for staff and patients.
 * Enables login using initial account setup tokens.
 * Code Review: DONE
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class TokenAuthService {

    private final UserTokenService userTokenService;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final RoleRepo roleRepo;
    private final AuthHelperService authHelperService;
    private final AppMessageSource ms;

    //#region Token Login

    /**
     * Authenticates staff using a token.
     */
    @Transactional
    public StaffLoginRes loginStaffWithToken(RequestMetadata metadata, @NotNull @Valid TokenLoginReq req) {
        // Validate and get token
        UserTokenEntity tokenEntity = validateAndGetStaffToken(req.getFacilityId(), req.getToken());

        // Fetch and validate staff
        StaffEntity staff = staffRepo.findById(tokenEntity.getStaffId())
                .orElseThrow(() -> new DataIntegrityException("Staff not found: " + tokenEntity.getStaffId()));

        validateStaffActive(staff);

        // Fetch and validate role
        RoleEntity role = roleRepo.findByFacilityIdAndRoleId(staff.getFacilityId(), staff.getRoleId())
                .orElseThrow(() -> new DataIntegrityException("Role not found: " + staff.getRoleId()));

        validateRoleActive(role);

        // Create session and build response
        String identifier = tokenEntity.getUserTokenId().toString();
        LoginRes loginRes = authHelperService.createTokenLoginSession(staff, role, identifier, metadata);

        // Deactivate token if needed
        userTokenService.deactivateTokenIfNeeded(tokenEntity);

        log.info("Staff logged in via token: staffId={}, tokenId={}", staff.getStaffId(), tokenEntity.getUserTokenId());

        return new StaffLoginRes((StaffSessionUser) loginRes.getUser(), loginRes.getAuthToken());
    }

    /**
     * Authenticates patient using a token.
     */
    @Transactional
    public PatientLoginRes loginPatientWithToken(RequestMetadata metadata, @NotNull @Valid TokenLoginReq req) {
        // Validate and get token
        UserTokenEntity tokenEntity = validateAndGetPatientToken(req.getFacilityId(), req.getToken());

        // Fetch and validate patient
        PatientEntity patient = patientRepo.findById(tokenEntity.getPatientId())
                .orElseThrow(() -> new DataIntegrityException("Patient not found: " + tokenEntity.getPatientId()));

        validatePatientActive(patient);

        // Create session and build response
        String identifier = tokenEntity.getUserTokenId().toString();
        LoginRes loginRes = authHelperService.createTokenLoginSession(patient, null, identifier, metadata);

        // Deactivate token if needed
        userTokenService.deactivateTokenIfNeeded(tokenEntity);

        log.info("Patient logged in via token: patientId={}, tokenId={}", patient.getPatientId(), tokenEntity.getUserTokenId());

        return new PatientLoginRes((PatientSessionUser) loginRes.getUser(), loginRes.getAuthToken());
    }
    //#endregion

    //#region Private Validation Methods

    private UserTokenEntity validateAndGetStaffToken(Long facilityId, String token) {
        return userTokenService.findValidToken(facilityId, token)
                .filter(UserTokenEntity::isStaffToken)
                .orElseThrow(() -> HttpException.unauthorized(
                        ms.get(MIdentityAccess.login_failed_title),
                        ms.get(MIdentityAccess.invalid_or_expired_token_detail)
                ));
    }

    private UserTokenEntity validateAndGetPatientToken(Long facilityId, String token) {
        return userTokenService.findValidToken(facilityId, token)
                .filter(UserTokenEntity::isPatientToken)
                .orElseThrow(() -> HttpException.unauthorized(
                        ms.get(MIdentityAccess.login_failed_title),
                        ms.get(MIdentityAccess.invalid_or_expired_token_detail)
                ));
    }

    private void validateStaffActive(StaffEntity staff) {
        if (Boolean.FALSE.equals(staff.getIsActive())) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.user_inactive_detail)
            );
        }
    }

    private void validateRoleActive(RoleEntity role) {
        if (Boolean.FALSE.equals(role.getIsActive())) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.role_inactive_detail)
            );
        }
    }

    private void validatePatientActive(PatientEntity patient) {
        if (Boolean.FALSE.equals(patient.getIsActive())) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.user_inactive_detail)
            );
        }
    }
    //#endregion
}