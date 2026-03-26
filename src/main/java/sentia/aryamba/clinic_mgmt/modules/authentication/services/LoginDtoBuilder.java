package sentia.aryamba.clinic_mgmt.modules.authentication.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.LoginRes;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.session.services.AuthTokenService;
import sentia.aryamba.clinic_mgmt.modules.session.services.SessionUserService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

/**
 * Builder service for authentication response DTOs.
 * <p>
 * Wraps SessionUserService and AuthTokenService to provide a clean API
 * for building LoginRes, SessionUser and AuthToken objects.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class LoginDtoBuilder {

    private final SessionUserService sessionUserService;
    private final AuthTokenService authTokenService;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final RoleRepo roleRepo;
    private final AppMessageSource ms;

    /**
     * Builds the complete login response for staff.
     *
     * @param staff   the staff entity
     * @param role    the role entity
     * @param session the login session entity
     * @return LoginRes containing user and auth token
     */
    public LoginRes buildLoginRes(@NotNull StaffEntity staff, @NotNull RoleEntity role, @NotNull LoginSessionEntity session) {
        StaffSessionUser sessionUser = sessionUserService.buildStaffSessionUser(staff, role);
        AuthToken token = authTokenService.generateTokenForStaff(staff, session);

        LoginRes res = new LoginRes();
        res.setUser(sessionUser);
        res.setAuthToken(token);
        return res;
    }

    /**
     * Builds the complete login response for patient.
     *
     * @param patient the patient entity
     * @param session the login session entity
     * @return LoginRes containing user and auth token
     */
    public LoginRes buildLoginRes(@NotNull PatientEntity patient, @NotNull LoginSessionEntity session) {
        PatientSessionUser sessionUser = sessionUserService.buildPatientSessionUser(patient);
        AuthToken token = authTokenService.generateTokenForPatient(patient, session);

        LoginRes res = new LoginRes();
        res.setUser(sessionUser);
        res.setAuthToken(token);
        return res;
    }

    // ========================================
    // Session User
    // ========================================

    /**
     * Builds staff session user DTO with role information.
     *
     * @param staff the staff entity
     * @return StaffSessionUser with all relevant details
     */
    @Transactional(readOnly = true)
    public StaffSessionUser buildStaffSessionUser(@NotNull StaffEntity staff) {
        RoleEntity role = roleRepo.findById(staff.getRoleId())
                .orElseThrow(() -> new DataIntegrityException(
                        "Role id " + staff.getRoleId() + " not found for staff id " + staff.getStaffId()
                ));
        return sessionUserService.buildStaffSessionUser(staff, role);
    }

    /**
     * Builds staff session user DTO with provided role.
     *
     * @param staff the staff entity
     * @param role  the role entity
     * @return StaffSessionUser with all relevant details
     */
    public StaffSessionUser buildStaffSessionUser(@NotNull StaffEntity staff, @NotNull RoleEntity role) {
        return sessionUserService.buildStaffSessionUser(staff, role);
    }

    /**
     * Builds patient session user DTO.
     *
     * @param patient the patient entity
     * @return PatientSessionUser with all relevant details
     */
    public PatientSessionUser buildPatientSessionUser(@NotNull PatientEntity patient) {
        return sessionUserService.buildPatientSessionUser(patient);
    }

    /**
     * Builds session user from token details.
     *
     * @param details the access token details from JWT
     * @return SessionUser (either StaffSessionUser or PatientSessionUser)
     * @throws HttpException if user not found or inactive
     */
    @Transactional(readOnly = true)
    public SessionUser buildSessionUser(@NotNull AccessTokenDetails details) {
        if (UserType.STAFF.equals(details.getUserType())) {
            return buildStaffUserFromToken(details);
        } else if (UserType.PATIENT.equals(details.getUserType())) {
            return buildPatientUserFromToken(details);
        }
        throw new IllegalArgumentException("Unsupported user type: " + details.getUserType());
    }

    // ========================================
    // Auth Token
    // ========================================

    /**
     * Generates auth token for staff.
     *
     * @param staff   the staff entity
     * @param session the login session entity
     * @return AuthToken containing signed JWT
     */
    public AuthToken buildAuthToken(@NotNull StaffEntity staff, @NotNull LoginSessionEntity session) {
        return authTokenService.generateTokenForStaff(staff, session);
    }

    /**
     * Generates auth token for patient.
     *
     * @param patient the patient entity
     * @param session the login session entity
     * @return AuthToken containing signed JWT
     */
    public AuthToken buildAuthToken(@NotNull PatientEntity patient, @NotNull LoginSessionEntity session) {
        return authTokenService.generateTokenForPatient(patient, session);
    }

    // ========================================
    // Private Helpers
    // ========================================

    /**
     * Builds staff session user from token details.
     * Fetches staff entity and validates active status.
     */
    private StaffSessionUser buildStaffUserFromToken(AccessTokenDetails details) {
        StaffEntity staff = staffRepo.findById(Long.parseLong(details.getUserId()))
                .orElseThrow(() -> HttpException.unauthorized(
                        ms.get(MIdentityAccess.login_failed_title),
                        ms.get(MIdentityAccess.user_not_found_detail)
                ));

        if (Boolean.FALSE.equals(staff.getIsActive())) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.user_inactive_detail)
            );
        }

        return buildStaffSessionUser(staff);
    }

    /**
     * Builds patient session user from token details.
     * Fetches patient entity and validates active status.
     */
    private PatientSessionUser buildPatientUserFromToken(AccessTokenDetails details) {
        PatientEntity patient = patientRepo.findById(details.getUserId())
                .orElseThrow(() -> HttpException.unauthorized(
                        ms.get(MIdentityAccess.login_failed_title),
                        ms.get(MIdentityAccess.user_not_found_detail)
                ));

        if (Boolean.FALSE.equals(patient.getIsActive())) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.user_inactive_detail)
            );
        }

        return buildPatientSessionUser(patient);
    }
}
