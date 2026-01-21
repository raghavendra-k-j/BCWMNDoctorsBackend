package sentia.aryamba.clinic_mgmt.modules.session.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.PatientConfig;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenEntity;
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenService;

import java.time.Duration;

/**
 * Handles token-based authentication for staff and patients.
 * Enables login using initial account setup tokens.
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
    private final AuthTokenService authTokenService;
    private final SessionUserService sessionUserService;
    private final AuthHelper authHelper;
    private final StaffConfig staffConfig;
    private final PatientConfig patientConfig;
    private final AppMessageSource ms;

    /**
     * Authenticates staff using a token.
     *
     * @param metadata request metadata (IP, User-Agent)
     * @param req      token login request
     * @return login response with session user and auth token
     */
    @Transactional
    public StaffLoginRes loginStaffWithToken(RequestMetadata metadata, @NotNull @Valid TokenLoginReq req) {
        // Validate token
        UserTokenEntity tokenEntity = userTokenService.validateToken(req.getFacilityId(), req.getToken()).filter(UserTokenEntity::isStaffToken).orElseThrow(() -> HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.invalid_or_expired_token_detail)));

        // Fetch and validate staff
        StaffEntity staff = staffRepo.findById(tokenEntity.getStaffId()).orElseThrow(() -> new DataInConsistentException("Staff not found: " + tokenEntity.getStaffId()));

        if (Boolean.FALSE.equals(staff.getIsActive())) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.user_inactive_detail));
        }

        // Fetch and validate role
        RoleEntity role = roleRepo.findById(staff.getRoleId()).orElseThrow(() -> new DataInConsistentException("Role not found: roleId=" + staff.getRoleId() + ", staffId=" + staff.getStaffId()));

        if (Boolean.FALSE.equals(role.getIsActive())) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.role_inactive_detail));
        }

        // Create session
        LoginSessionEntity session = createSession(metadata, UserType.STAFF, staff.getStaffId(), null, tokenEntity.getUserTokenId(), staffConfig.getSessionTtl());

        // Generate auth token and build session user
        AuthToken token = authTokenService.generateTokenForStaff(staff, session);
        StaffSessionUser sessionUser = sessionUserService.buildStaffSessionUser(staff, role);

        userTokenService.deactivateTokenIfNeeded(tokenEntity);
        log.info("Staff logged in via token: staffId={}, tokenId={}, facilityId={}", staff.getStaffId(), tokenEntity.getUserTokenId(), staff.getFacilityId());

        return new StaffLoginRes(sessionUser, token);
    }

    /**
     * Authenticates patient using a token.
     *
     * @param metadata request metadata (IP, User-Agent)
     * @param req      token login request
     * @return login response with session user and auth token
     */
    @Transactional
    public PatientLoginRes loginPatientWithToken(RequestMetadata metadata, @NotNull @Valid TokenLoginReq req) {
        // Validate token
        UserTokenEntity tokenEntity = userTokenService.validateToken(req.getFacilityId(), req.getToken()).filter(UserTokenEntity::isPatientToken).orElseThrow(() -> HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.invalid_or_expired_token_detail)));

        // Fetch and validate patient
        PatientEntity patient = patientRepo.findById(tokenEntity.getPatientId()).orElseThrow(() -> new DataInConsistentException("Patient not found: " + tokenEntity.getPatientId()));

        if (Boolean.FALSE.equals(patient.getIsActive())) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.user_inactive_detail));
        }

        // Create session
        LoginSessionEntity session = createSession(metadata, UserType.PATIENT, null, patient.getPatientId(), tokenEntity.getUserTokenId(), patientConfig.getSessionTtl());

        // Generate auth token and build session user
        AuthToken token = authTokenService.generateTokenForPatient(patient, session);
        PatientSessionUser sessionUser = sessionUserService.buildPatientSessionUser(patient);

        userTokenService.deactivateTokenIfNeeded(tokenEntity);
        log.info("Patient logged in via token: patientId={}, tokenId={}, facilityId={}", patient.getPatientId(), tokenEntity.getUserTokenId(), patient.getFacilityId());

        return new PatientLoginRes(sessionUser, token);
    }

    /**
     * Creates and persists a new login session.
     */
    private LoginSessionEntity createSession(RequestMetadata metadata, UserType userType, Long staffId, String patientId, Long tokenId, Duration sessionTtl) {
        LoginSessionEntity session = authHelper.createBaseSession(metadata, sessionTtl);
        session.setUserType(userType);
        session.setStaffId(staffId);
        session.setPatientId(patientId);
        session.setIdentifier(tokenId.toString());
        return authHelper.saveSession(session);
    }
}