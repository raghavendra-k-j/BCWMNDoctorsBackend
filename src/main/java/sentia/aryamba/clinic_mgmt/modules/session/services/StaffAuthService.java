package sentia.aryamba.clinic_mgmt.modules.session.services;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.modules.commons.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.entities.StaffLoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.AuthToken;
import sentia.aryamba.clinic_mgmt.modules.session.models.StaffAccessTokenDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.StaffLoginReq;
import sentia.aryamba.clinic_mgmt.modules.session.models.StaffLoginRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.StaffSessionUser;
import sentia.aryamba.clinic_mgmt.modules.session.repos.StaffLoginSessionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class StaffAuthService {

    private final StaffLoginSessionRepo sessionRepo;
    private final PasswordService passwordService;
    private final StaffRepo staffRepo;
    private final StaffAuthTokenService authTokenService;
    private final UIDService uidService;
    private final StaffSessionService staffSessionService;
    private final StaffConfig settings;

    // Handles sign-in, optionally logs out all prior sessions, creates a new session, returns token + user snapshot
    @Transactional
    public StaffLoginRes login(StaffLoginReq req) {
        // validate request payload and normalizePageParams strings
        validateAndSanitizeLoginReq(req);

        // find staff by identifier scoped to facility/branch
        StaffEntity staff = findStaff(req.getFacilityId(), req.getBranchId(), req.getIdentifier())
                .orElseThrow(() -> HttpException.unauthorized("Invalid credentials"));

        // ensure staff account is active
        if (Boolean.FALSE.equals(staff.getIsActive())) {
            throw HttpException.unauthorized("User inactive");
        }

        // verify password against stored encode
        if (!passwordService.matches(req.getPassword(), staff.getPasswordHash())) {
            // TODO: increment login-attempt counter and add rate limiting / lockout
            throw HttpException.unauthorized("Invalid credentials");
        }

        // optionally log out all previous active sessions
        if (settings.isLogoutAllSessionsOnNewLogin()) {
            logoutAllActiveSessionsForStaff(staff.getId());
        }

        // create and persist a new login session
        StaffLoginSessionEntity session = createSession(req, staff);

        // generate a bearer access token bound to the session
        // TODO: replace with JWT (signed, exp/nbf, refresh tokens)
        AuthToken token = authTokenService.generateAuthTokenForStaff(staff, session);

        // build a lightweight session user (includes role info)
        // TODO: attach real permissions once permission model is available
        StaffSessionUser sessionUser = staffSessionService.build(staff);

        // assemble and return the login response
        StaffLoginRes res = new StaffLoginRes();
        res.setUser(sessionUser);
        res.setAuthToken(token);
        // TODO: add audit log for successful login
        return res;
    }

    // Ends the current session using the Authorization header
    @Transactional
    public void logout(HttpServletRequest request) {
        // decode token from Authorization header
        StaffAccessTokenDetails details = decodeFromAuthHeader(request);

        // load and validate active session
        StaffLoginSessionEntity session = getActiveSessionOrThrow(details);

        // deactivate session and stamp logout time
        session.setIsActive(false);
        session.setLogoutAt(LocalDateTime.now());
        sessionRepo.save(session);
        // TODO: add audit log for logout; consider global revoke option
    }

    // Returns the current session's user snapshot from Authorization header
    @Transactional(readOnly = true)
    public StaffSessionUser getSessionDetails(HttpServletRequest request) {
        // decode token from Authorization header
        StaffAccessTokenDetails details = decodeFromAuthHeader(request);

        // load and validate active session
        StaffLoginSessionEntity session = getActiveSessionOrThrow(details);

        // fetch staff and ensure active
        StaffEntity staff = staffRepo.findById(session.getStaffId())
                .orElseThrow(() -> HttpException.unauthorized("User not found"));
        if (Boolean.FALSE.equals(staff.getIsActive())) {
            throw HttpException.unauthorized("User inactive");
        }

        // return a lightweight session user snapshot
        return staffSessionService.build(staff);
    }

    // Bulk-deactivate all active sessions for a staff
    private void logoutAllActiveSessionsForStaff(Long staffId) {
        LocalDateTime now = LocalDateTime.now();
        sessionRepo.bulkDeactivateActiveSessionsForStaff(staffId, now);
    }

    // Extracts and decodes token from Authorization header
    private StaffAccessTokenDetails decodeFromAuthHeader(HttpServletRequest request) {
        if (request == null) {
            throw HttpException.unauthorized("Authorization required");
        }
        String authHeader = request.getHeader("Authorization");
        if (StringUtils.isBlank(authHeader)) {
            throw HttpException.unauthorized("Authorization required");
        }
        return authTokenService.decodeFromAuthHeader(authHeader);
    }

    // Ensures the session referenced by token is present, active, unexpired, and matches the token session id
    private StaffLoginSessionEntity getActiveSessionOrThrow(StaffAccessTokenDetails details) {
        // token must carry a login id
        if (details == null || details.getLoginId() == null) {
            throw HttpException.unauthorized("Invalid session");
        }

        // fetch session row
        StaffLoginSessionEntity session = sessionRepo.findById(details.getLoginId())
                .orElseThrow(() -> HttpException.unauthorized("Session not found"));

        // must be active and not already logged out
        if (Boolean.FALSE.equals(session.getIsActive()) || session.getLogoutAt() != null) {
            throw HttpException.unauthorized("Session is inactive");
        }

        // verify expiry if TTL is set
        LocalDateTime now = LocalDateTime.now();
        if (session.getExpiresAt() != null && !session.getExpiresAt().isAfter(now)) {
            throw HttpException.unauthorized("Session expired");
        }

        // confirm token session id matches DB session id
        if (StringUtils.isNotBlank(details.getLoginSessionId())
                && !StringUtils.equals(details.getLoginSessionId(), session.getSessionId())) {
            throw HttpException.unauthorized("Session mismatch");
        }

        return session;
    }

    // Validates body fields and normalizes strings
    private void validateAndSanitizeLoginReq(StaffLoginReq req) {
        if (req == null) {
            throw HttpException.requestBodyRequired();
        }
        if (req.getFacilityId() == null) {
            throw HttpException.badRequest("facilityId is required");
        }
        if (req.getBranchId() == null) {
            throw HttpException.badRequest("branchId is required");
        }
        req.setIdentifier(StringUtils.trimToNull(req.getIdentifier()));
        req.setPassword(StringUtils.trimToNull(req.getPassword()));
        if (req.getIdentifier() == null) {
            throw HttpException.badRequest("identifier is required");
        }
        if (req.getPassword() == null) {
            throw HttpException.badRequest("password is required");
        }
        // TODO: normalizePageParams phone numbers to E.164; add captcha/rate limits if public
    }

    // Looks up staff by email/phone/username within facility/branch
    private Optional<StaffEntity> findStaff(Long facilityId, Long branchId, String identifier) {
        String id = StringUtils.trimToEmpty(identifier);
        boolean looksEmail = id.contains("@");
        boolean looksPhone = StringUtils.isNumeric(StringUtils.replaceEach(
                id, new String[]{"+", " ", "-", "(", ")"},
                new String[]{"", "", "", "", ""}));

        if (looksEmail) {
            return staffRepo.findFirstByFacilityIdAndBranchIdAndEmailIgnoreCase(facilityId, branchId, id);
        }
        if (looksPhone) {
            return staffRepo.findFirstByFacilityIdAndBranchIdAndPhone(facilityId, branchId, id);
        }
        return staffRepo.findFirstByFacilityIdAndBranchIdAndUsernameIgnoreCase(facilityId, branchId, id);
    }

    // Creates a new session row and applies TTL from settings
    private StaffLoginSessionEntity createSession(StaffLoginReq req, StaffEntity staff) {
        LocalDateTime now = LocalDateTime.now();

        StaffLoginSessionEntity s = new StaffLoginSessionEntity();
        s.setFacilityId(staff.getFacilityId());
        s.setBranchId(staff.getBranchId());
        s.setStaffId(staff.getId());
        s.setIdentifierUsed(req.getIdentifier());
        s.setEmail(staff.getEmail());
        s.setUsername(staff.getUsername());
        s.setPhone(staff.getPhone());
        s.setSessionId(uidService.generateUID());
        s.setLoginAt(now);
        s.setExpiresAt((settings.getSessionTtl() != null) ? now.plus(settings.getSessionTtl()) : null);
        s.setLogoutAt(null);
        // TODO: capture IP/User-Agent here if needed
        s.setIpAddress(null);
        s.setUserAgent(null);
        s.setIsActive(true);
        // TODO: add audit log for session creation
        return sessionRepo.save(s);
    }
}
