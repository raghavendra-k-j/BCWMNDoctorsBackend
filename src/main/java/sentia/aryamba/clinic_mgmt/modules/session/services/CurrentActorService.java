package sentia.aryamba.clinic_mgmt.modules.session.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.authentication.services.AuthConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.authentication.services.AuthDtoBuilder;
import sentia.aryamba.clinic_mgmt.modules.authentication.services.AuthTokenService;
import sentia.aryamba.clinic_mgmt.modules.authentication.constants.AuthErrorCodes;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.constants.LoginSessionConst;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.session.repos.LoginSessionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Resolves the current authenticated actor (Staff or Patient) from HTTP requests or JWT tokens.
 * Validates session state and builds the appropriate {@link CurrentActor} subclass.
 */
@Service
@RequiredArgsConstructor
public class CurrentActorService {

    private final AuthTokenService authTokenService;
    private final AuthConfigHelper authConfigHelper;
    private final LoginSessionRepo sessionRepo;
    private final PatientRepo patientRepo;
    private final StaffRepo staffRepo;
    private final RoleRepo roleRepo;
    private final AuthDtoBuilder authDtoBuilder;
    private final AppMessageSource ms;

    /**
     * @deprecated Use {@link #requireStaffFromRequest(HttpServletRequest)} instead.
     */
    @Deprecated
    public CurrentStaff requireFromRequest(HttpServletRequest request) {
        return requireStaffFromRequest(request);
    }

    /**
     * @deprecated Use {@link #staffFromRequest(HttpServletRequest)} instead.
     */
    @Deprecated
    public CurrentStaff fromRequest(HttpServletRequest request) {
        return staffFromRequest(request);
    }

    /**
     * @deprecated Use {@link #requireActorFromToken(String)} and cast to CurrentStaff instead.
     */
    @Deprecated
    public CurrentStaff requireFromToken(String token) {
        CurrentActor actor = requireActorFromToken(token);
        if (!(actor instanceof CurrentStaff)) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.access_denied_title), ms.get(MIdentityAccess.staff_auth_required_detail));
        }
        return (CurrentStaff) actor;
    }

    /**
     * @deprecated Use {@link #actorFromToken(String)} and instanceof check instead.
     */
    @Deprecated
    public CurrentStaff fromToken(String token) {
        CurrentActor actor = actorFromToken(token);
        return (actor instanceof CurrentStaff) ? (CurrentStaff) actor : null;
    }

    /**
     * Returns authenticated staff from request, throws if not authenticated or not staff.
     */
    public CurrentStaff requireStaffFromRequest(HttpServletRequest request) {
        CurrentStaff cs = staffFromRequest(request);
        if (cs == null) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.access_denied_title), ms.get(MIdentityAccess.staff_auth_required_detail));
        }
        return cs;
    }

    /**
     * Returns authenticated staff from request, or null if not authenticated/not staff.
     */
    public CurrentStaff staffFromRequest(HttpServletRequest request) {
        CurrentActor actor = actorFromRequest(request);
        return (actor instanceof CurrentStaff) ? (CurrentStaff) actor : null;
    }

    /**
     * Returns authenticated patient from request, throws if not authenticated or not patient.
     */
    public CurrentPatient requirePatientFromRequest(HttpServletRequest request) {
        CurrentPatient cp = patientFromRequest(request);
        if (cp == null) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.access_denied_title), ms.get(MIdentityAccess.patient_auth_required_detail));
        }
        return cp;
    }

    /**
     * Returns authenticated patient from request, or null if not authenticated/not patient.
     */
    public CurrentPatient patientFromRequest(HttpServletRequest request) {
        CurrentActor actor = actorFromRequest(request);
        return (actor instanceof CurrentPatient) ? (CurrentPatient) actor : null;
    }

    /**
     * Returns authenticated actor from request, throws if not authenticated.
     */
    public CurrentActor requireActorFromRequest(HttpServletRequest request) {
        CurrentActor actor = actorFromRequest(request);
        if (actor == null) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.access_denied_title), ms.get(MIdentityAccess.auth_required_detail));
        }
        return actor;
    }

    /**
     * Returns authenticated actor from request, or null if not authenticated.
     */
    public CurrentActor actorFromRequest(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        String authHeader = request.getHeader("Authorization");
        if (StringUtils.isBlank(authHeader)) {
            return null;
        }

        AccessTokenDetails details;
        try {
            details = authTokenService.decodeFromAuthHeader(authHeader);
        } catch (IllegalArgumentException ex) {
            if (shouldReturnNullForJwtException(ex)) {
                return null;
            }
            // This should never be reached since shouldReturnNullForJwtException
            // always either throws or returns true, but added for compiler safety
            return null;
        }

        return validateAndBuild(details);
    }

    /**
     * Returns authenticated actor from token, throws if invalid.
     */
    public CurrentActor requireActorFromToken(String token) {
        CurrentActor actor = actorFromToken(token);
        if (actor == null) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.access_denied_title), ms.get(MIdentityAccess.token_invalid_detail));
        }
        return actor;
    }

    /**
     * Returns authenticated actor from token, or null if invalid.
     */
    public CurrentActor actorFromToken(String token) {
        if (StringUtils.isBlank(token)) {
            return null;
        }

        AccessTokenDetails details;
        try {
            details = authTokenService.decodeFromAuthHeader("Bearer " + token);
        } catch (IllegalArgumentException ex) {
            if (shouldReturnNullForJwtException(ex)) {
                return null;
            }
            // This should never be reached since shouldReturnNullForJwtException
            // always either throws or returns true, but added for compiler safety
            return null;
        }

        return validateAndBuild(details);
    }

    private CurrentActor validateAndBuild(AccessTokenDetails tokenDetails) {
        if (tokenDetails == null) {
            return null;
        }

        if (tokenDetails.getSessionId() == null) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.session_invalid_title), ms.get(MIdentityAccess.session_not_found_detail));
        }

        LoginSessionEntity session = sessionRepo.findById(tokenDetails.getSessionId()).orElseThrow(() -> HttpException.unauthorized(ms.get(MIdentityAccess.session_invalid_title), ms.get(MIdentityAccess.session_not_found_detail)));

        if (Boolean.FALSE.equals(session.getIsActive()) || session.getLogoutAt() != null) {
            throw buildSessionTerminationException(tokenDetails, session.getLogoutReason());
        }

        LocalDateTime now = LocalDateTime.now();
        if (session.getExpiresAt() != null && !session.getExpiresAt().isAfter(now)) {
            throw buildSessionException(
                    ms.get(MIdentityAccess.session_expired_title),
                    ms.get(MIdentityAccess.session_expired_detail),
                    AuthErrorCodes.SESSION_TIMEOUT,
                    tokenDetails
            );
        }

        if (StringUtils.isNotBlank(tokenDetails.getSessionSecretKey()) && !StringUtils.equals(tokenDetails.getSessionSecretKey(), session.getSecretKey())) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.session_invalid_title), ms.get(MIdentityAccess.session_mismatch_detail));
        }

        if (tokenDetails.isSuperAdmin()) {
            return buildCurrentSuperAdmin(tokenDetails, session);
        } else if (tokenDetails.isStaff()) {
            return buildCurrentStaff(tokenDetails, session);
        } else if (tokenDetails.isPatient()) {
            return buildCurrentPatient(tokenDetails, session);
        }


        return null;
    }

    private HttpException buildSessionTerminationException(AccessTokenDetails tokenDetails, LogoutReason reason) {
        if (reason == LogoutReason.LOGGED_IN_ELSEWHERE) {
            return buildSessionException(
                    ms.get(MIdentityAccess.session_expired_title),
                    ms.get(MIdentityAccess.session_logged_out_elsewhere_detail),
                    AuthErrorCodes.SESSION_LOGGED_IN_ELSEWHERE,
                    tokenDetails
            );
        }

        if (reason == LogoutReason.SESSION_EXPIRED) {
            return buildSessionException(
                    ms.get(MIdentityAccess.session_expired_title),
                    ms.get(MIdentityAccess.session_expired_detail),
                    AuthErrorCodes.SESSION_TIMEOUT,
                    tokenDetails
            );
        }

        return buildSessionException(
                ms.get(MIdentityAccess.session_expired_title),
                ms.get(MIdentityAccess.session_inactive_detail),
                AuthErrorCodes.SESSION_ENDED,
                tokenDetails
        );
    }

    private HttpException buildSessionException(
            String title,
            String detail,
            String errorCode,
            AccessTokenDetails tokenDetails
    ) {
        HttpError error = HttpError.unauthorized(title, detail)
                .withErrorCode(errorCode)
                .withData(buildSessionErrorData(errorCode, tokenDetails));
        return HttpException.fromError(error);
    }

    private Map<String, Object> buildSessionErrorData(String errorCode, AccessTokenDetails tokenDetails) {
        Map<String, Object> data = new HashMap<>();
        data.put("reason", errorCode);

        Integer timeoutMinutes = resolveSessionTimeoutMinutes(tokenDetails);
        if (timeoutMinutes != null) {
            data.put("timeoutMinutes", timeoutMinutes);
        }

        return data;
    }

    private Integer resolveSessionTimeoutMinutes(AccessTokenDetails tokenDetails) {
        if (tokenDetails == null || tokenDetails.getFacilityId() == null || tokenDetails.getUserType() == null) {
            return null;
        }

        try {
            return authConfigHelper.getSessionTtlMinutes(tokenDetails.getFacilityId(), tokenDetails.getUserType());
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private AccessTokenDetails buildAccessTokenDetailsFromClaims(Claims claims) {
        if (claims == null) {
            return null;
        }

        try {
            UserType userType = UserType.requireFromValue(claims.get(LoginSessionConst.CLAIM_USER_TYPE, String.class));
            Long staffRoleId = UserType.STAFF.equals(userType)
                    ? claims.get(LoginSessionConst.CLAIM_STAFF_ROLE_ID, Long.class)
                    : null;

            return new AccessTokenDetails(
                    userType,
                    claims.get(LoginSessionConst.CLAIM_FACILITY_ID, Long.class),
                    claims.get(LoginSessionConst.CLAIM_USER_ID, String.class),
                    claims.get(LoginSessionConst.CLAIM_SESSION_ID, Long.class),
                    claims.get(LoginSessionConst.CLAIM_SESSION_SECRET, String.class),
                    staffRoleId
            );
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private CurrentStaff buildCurrentStaff(AccessTokenDetails tokenDetails, LoginSessionEntity session) {
        if (!session.isStaffSession()) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.session_invalid_title), ms.get(MIdentityAccess.session_type_expected_staff_detail));
        }

        StaffEntity staff = staffRepo.findByStaffId(Long.parseLong(tokenDetails.getUserId())).orElseThrow(() -> HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.staff_not_found_detail)));

        if (Boolean.FALSE.equals(staff.getIsActive())) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.staff_inactive_detail));
        }

        // Verify role is active
        RoleEntity role = roleRepo.findById(staff.getRoleId()).orElseThrow(() -> HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.role_inactive_detail)));
        if (Boolean.FALSE.equals(role.getIsActive())) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.role_inactive_detail));
        }

        if (tokenDetails.getFacilityId() != null && !tokenDetails.getFacilityId().equals(staff.getFacilityId())) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.access_denied_title), ms.get(MIdentityAccess.facility_mismatch_detail));
        }

        return authDtoBuilder.buildCurrentStaff(staff, role);
    }

    private CurrentPatient buildCurrentPatient(AccessTokenDetails tokenDetails, LoginSessionEntity session) {
        if (!session.isPatientSession()) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.session_invalid_title), ms.get(MIdentityAccess.session_type_expected_patient_detail));
        }

        PatientEntity patient = patientRepo.findById(tokenDetails.getUserId()).orElseThrow(() -> HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.patient_not_found_detail)));

        if (Boolean.FALSE.equals(patient.getIsActive())) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.patient_inactive_detail));
        }

        if (tokenDetails.getFacilityId() != null && !tokenDetails.getFacilityId().equals(patient.getFacilityId())) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.access_denied_title), ms.get(MIdentityAccess.facility_mismatch_detail));
        }

        return authDtoBuilder.buildCurrentPatient(patient);
    }

    private CurrentStaff buildCurrentSuperAdmin(AccessTokenDetails tokenDetails, LoginSessionEntity session) {
        if (!session.isStaffSession()) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.session_invalid_title), ms.get(MIdentityAccess.session_type_expected_staff_detail));
        }

        StaffEntity staff = staffRepo.findByStaffIdAndRoleId(Long.parseLong(tokenDetails.getUserId()), 4).orElseThrow(() -> HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.staff_not_found_detail)));

        if (Boolean.FALSE.equals(staff.getIsActive())) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.staff_inactive_detail));
        }

        // Verify role is active
        RoleEntity role = roleRepo.findById(staff.getRoleId()).orElseThrow(() -> HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.role_inactive_detail)));
        if (Boolean.FALSE.equals(role.getIsActive())) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.login_failed_title), ms.get(MIdentityAccess.role_inactive_detail));
        }

        if (tokenDetails.getFacilityId() != null && !tokenDetails.getFacilityId().equals(staff.getFacilityId())) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.access_denied_title), ms.get(MIdentityAccess.facility_mismatch_detail));
        }

        return authDtoBuilder.buildCurrentStaff(staff, role);
    }

    /**
     * Handles JWT decode exceptions. Checks if the exception is caused by an expired JWT token
     * and throws the appropriate session expiry error. Returns false for other JWT errors
     * (indicating the caller should return null).
     *
     * @throws HttpException if the JWT token is expired
     * @return false if the exception should result in returning null
     */
    private boolean shouldReturnNullForJwtException(IllegalArgumentException ex) {
        Throwable cause = ex.getCause();
        if (cause instanceof JwtException) {
            // Find the root cause - it might be wrapped
            Throwable rootCause = cause;
            while (rootCause.getCause() != null) {
                rootCause = rootCause.getCause();
            }
            if (rootCause instanceof ExpiredJwtException expiredJwtException) {
                throw buildSessionException(
                        ms.get(MIdentityAccess.session_expired_title),
                        ms.get(MIdentityAccess.session_expired_detail),
                        AuthErrorCodes.SESSION_TIMEOUT,
                        buildAccessTokenDetailsFromClaims(expiredJwtException.getClaims())
                );
            }
        }
        return true; // For other JWT errors, return null
    }

}
