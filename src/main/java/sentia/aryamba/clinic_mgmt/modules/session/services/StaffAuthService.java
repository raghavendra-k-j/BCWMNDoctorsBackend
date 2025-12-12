package sentia.aryamba.clinic_mgmt.modules.session.services;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MAuth;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.Optional;

@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class StaffAuthService {

    private final StaffRepo staffRepo;
    private final RoleRepo roleRepo;
    private final AuthTokenService authTokenService;
    private final SessionUserService sessionUserService;
    private final AuthHelper authHelper;
    private final StaffConfig staffConfig;
    private final AppMessageSource ms;

    /**
     * Handles staff sign-in, optionally logs out all prior sessions,
     * creates a new session, and returns token + user snapshot.
     *
     * @param request the HTTP servlet request (for capturing IP/User-Agent)
     * @param req     the login request containing credentials
     */
    @Transactional
    public StaffLoginRes login(HttpServletRequest request, @NotNull @Valid StaffLoginReq req) {
        // Trim all string fields
        StringTrimmer.trimAllStringsToNull(req);

        // Determine identifier type for error messages
        String identifierType = getIdentifierType(req.getIdentifier());

        // Find staff by identifier scoped to facility/branch
        StaffEntity staff = findStaff(req.getFacilityId(), req.getIdentifier())
                .orElseThrow(() -> HttpException.unauthorized(
                        ms.get(MAuth.login_failed_title),
                        ms.get(MAuth.invalid_credentials_detail, identifierType)
                ));

        // Ensure staff account is active
        if (Boolean.FALSE.equals(staff.getIsActive())) {
            throw HttpException.unauthorized(
                    ms.get(MAuth.login_failed_title),
                    ms.get(MAuth.user_inactive_detail)
            );
        }

        // Fetch and verify role is active
        RoleEntity role = roleRepo.findById(staff.getRoleId()).orElseThrow(() -> new DataInConsistentException("Role id " + staff.getRoleId() + " assigned to staff id " + staff.getStaffId() + " not found"));
        if (Boolean.FALSE.equals(role.getIsActive())) {
            throw HttpException.unauthorized(
                    ms.get(MAuth.login_failed_title),
                    ms.get(MAuth.role_inactive_detail)
            );
        }

        // Verify password (checks master password if enabled, then stored hash)
        if (!authHelper.isPasswordValid(req.getPassword(), staff.getPasswordHash())) {
            throw HttpException.unauthorized(
                    ms.get(MAuth.login_failed_title),
                    ms.get(MAuth.invalid_credentials_detail, identifierType)
            );
        }

        // Optionally log out all previous active sessions
        if (staffConfig.isLogoutAllSessionsOnNewLogin()) {
            authHelper.logoutAllActiveSessionsForUser(UserType.STAFF, staff.getStaffId());
        }

        // Create and persist a new login session
        LoginSessionEntity session = createSession(request, req, staff);

        // Generate a bearer access token bound to the session
        AuthToken token = authTokenService.generateTokenForStaff(staff, session);

        // Build a lightweight session user (includes role info)
        StaffSessionUser sessionUser = sessionUserService.buildStaffSessionUser(staff, role);

        // Assemble and return the login response
        StaffLoginRes res = new StaffLoginRes();
        res.setUser(sessionUser);
        res.setAuthToken(token);
        return res;
    }

    /**
     * Ends the current session using the Authorization header.
     */
    @Transactional
    public void logout(HttpServletRequest request) {
        authHelper.logoutCurrentSession(request, UserType.STAFF);
    }

    /**
     * Returns the current session's user snapshot from Authorization header.
     */
    @Transactional(readOnly = true)
    public StaffSessionUser getSessionDetails(HttpServletRequest request) {
        // Decode token and validate session using AuthHelper
        AccessTokenDetails details = authHelper.decodeFromAuthHeader(request);
        LoginSessionEntity session = authHelper.getActiveSessionOrThrow(details, UserType.STAFF);

        // Fetch staff and ensure active
        StaffEntity staff = staffRepo.findById(session.getStaffId()).orElseThrow(() -> HttpException.unauthorized(ms.get(MAuth.login_failed_title), ms.get(MAuth.user_not_found_detail)));

        if (Boolean.FALSE.equals(staff.getIsActive())) {
            throw HttpException.unauthorized(ms.get(MAuth.login_failed_title), ms.get(MAuth.user_inactive_detail));
        }

        // Return a lightweight session user snapshot
        return sessionUserService.buildStaffSessionUser(staff);
    }

    // ========================================
    // Private Helper Methods
    // ========================================

    /**
     * Looks up staff by email/phone/username within facility/branch.
     */
    private Optional<StaffEntity> findStaff(Long facilityId, String identifier) {
        String id = StringUtils.trimToEmpty(identifier);

        if (authHelper.looksLikeEmail(id)) {
            return staffRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, id);
        }
        if (authHelper.looksLikePhone(id)) {
            return staffRepo.findFirstByFacilityIdAndPhone(facilityId, id);
        }
        // Default: treat as username
        return staffRepo.findFirstByFacilityIdAndUsernameIgnoreCase(facilityId, id);
    }

    /**
     * Determines the type of identifier for error messaging.
     *
     * @return "email", "phone", or "username" based on identifier format
     */
    private String getIdentifierType(String identifier) {
        String id = StringUtils.trimToEmpty(identifier);
        if (authHelper.looksLikeEmail(id)) {
            return "email";
        }
        if (authHelper.looksLikePhone(id)) {
            return "phone";
        }
        return "username";
    }

    /**
     * Creates a new session row for the staff member.
     * Uses AuthHelper for common session fields (secretKey, timestamps, IP, User-Agent).
     *
     * @param request the HTTP servlet request for metadata extraction
     * @param req     the login request
     * @param staff   the staff entity
     */
    private LoginSessionEntity createSession(HttpServletRequest request, StaffLoginReq req, StaffEntity staff) {
        // Create base session with common fields
        LoginSessionEntity session = authHelper.createBaseSession(request, staffConfig.getSessionTtl());

        // Set staff-specific fields
        session.setUserType(UserType.STAFF);
        session.setStaffId(staff.getStaffId());
        session.setPatientId(null);
        session.setIdentifier(req.getIdentifier());

        return authHelper.saveSession(session);
    }
}
