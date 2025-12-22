package sentia.aryamba.clinic_mgmt.modules.session.services;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.AuthConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.commons.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.models.LogoutReason;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.AccessTokenDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.repos.LoginSessionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Helper service for common authentication operations shared between Staff and Patient auth services.
 * Provides centralized session management, validation, and logout functionality.
 */
@Service
@RequiredArgsConstructor
public class AuthHelper {

    /**
     * Default session time-to-live (24 hours) used when no TTL is configured.
     * This ensures sessions always expire for security purposes.
     */
    public static final Duration DEFAULT_SESSION_TTL = Duration.ofHours(24);

    private final AuthConfig authConfig;
    private final PasswordService passwordService;
    private final AuthTokenService authTokenService;
    private final LoginSessionRepo sessionRepo;
    private final UIDService uidService;
    private final AppMessageSource ms;

    // ========================================
    // Password Validation
    // ========================================

    /**
     * Verifies if the provided password is valid.
     * Checks against master password (if enabled) or the stored password hash.
     *
     * @param rawPassword the plain-text password to verify
     * @param storedHash  the stored password hash to compare against
     * @return true if password is valid (either matches hash or is master password)
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean isPasswordValid(String rawPassword, String storedHash) {
        if (StringUtils.isBlank(rawPassword)) {
            return false;
        }

        if (isMasterPassword(rawPassword)) {
            return true;
        }

        return passwordService.matches(rawPassword, storedHash);
    }

    /**
     * Checks if the provided password matches the configured master password.
     * Only returns true if master password is enabled and the password matches.
     */
    public boolean isMasterPassword(String password) {
        if (!authConfig.isMasterPasswordEnabled()) {
            return false;
        }

        String masterPassword = authConfig.getMasterPassword();
        if (StringUtils.isBlank(masterPassword)) {
            return false;
        }

        return masterPassword.equals(password);
    }

    // ========================================
    // Identifier Type Detection
    // ========================================

    /**
     * Checks if the given identifier looks like an email address.
     *
     * @param identifier the identifier to check
     * @return true if the identifier contains '@' symbol
     */
    public boolean looksLikeEmail(String identifier) {
        return StringUtils.isNotBlank(identifier) && identifier.contains("@");
    }

    /**
     * Checks if the given identifier looks like a phone number.
     * Strips common phone formatting characters before checking if remaining is numeric.
     *
     * @param identifier the identifier to check
     * @return true if the identifier appears to be a phone number
     */
    public boolean looksLikePhone(String identifier) {
        if (StringUtils.isBlank(identifier)) {
            return false;
        }
        String stripped = StringUtils.replaceEach(identifier, new String[]{"+", " ", "-", "(", ")"}, new String[]{"", "", "", "", ""});
        return StringUtils.isNumeric(stripped);
    }

    // ========================================
    // Request Metadata Extraction
    // ========================================

    /**
     * Common proxy headers to check for client IP (in order of preference).
     * These headers are set by various proxy servers and load balancers.
     */
    private static final String[] IP_HEADER_CANDIDATES = {"X-Forwarded-For",      // Standard header for proxied requests
            "X-Real-IP",            // Nginx proxy header
            "Proxy-Client-IP",      // Apache and others
            "WL-Proxy-Client-IP",   // WebLogic proxy
            "HTTP_X_FORWARDED_FOR", "HTTP_X_FORWARDED", "HTTP_X_CLUSTER_CLIENT_IP", "HTTP_CLIENT_IP", "HTTP_FORWARDED_FOR", "HTTP_FORWARDED", "HTTP_VIA", "REMOTE_ADDR"};

    /**
     * Extracts the client IP address from the HTTP request.
     * Handles proxy servers by checking common forwarding headers first,
     * then falls back to the direct remote address.
     *
     * @param request the HTTP servlet request
     * @return the client IP address, or null if request is null
     */
    public String getClientIpAddress(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        // Check proxy headers first
        for (String header : IP_HEADER_CANDIDATES) {
            String ip = request.getHeader(header);
            if (isValidIpHeader(ip)) {
                // X-Forwarded-For may contain multiple IPs, take the first (original client)
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        }

        // Fall back to remote address
        return request.getRemoteAddr();
    }

    /**
     * Checks if an IP header value is valid (not blank and not "unknown").
     */
    private boolean isValidIpHeader(String ip) {
        return StringUtils.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip);
    }

    /**
     * Extracts the User-Agent header from the HTTP request.
     *
     * @param request the HTTP servlet request
     * @return the User-Agent string, or null if not present or request is null
     */
    public String getUserAgent(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        return StringUtils.trimToNull(request.getHeader("User-Agent"));
    }

    /**
     * Extracts a truncated User-Agent string (max 255 chars) for database storage.
     *
     * @param request the HTTP servlet request
     * @return the truncated User-Agent string, or null if not present
     */
    public String getUserAgentTruncated(HttpServletRequest request) {
        String userAgent = getUserAgent(request);
        if (userAgent != null && userAgent.length() > 255) {
            return userAgent.substring(0, 255);
        }
        return userAgent;
    }

    // ========================================
    // Token Extraction
    // ========================================

    /**
     * Extracts and decodes access token from Authorization header.
     *
     * @param request the HTTP servlet request containing Authorization header
     * @return decoded access token details
     * @throws HttpException if request is null or Authorization header is missing/blank
     */
    public AccessTokenDetails decodeFromAuthHeader(HttpServletRequest request) {
        if (request == null) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.access_denied_title), ms.get(MIdentityAccess.auth_required_detail));
        }

        String authHeader = request.getHeader("Authorization");
        if (StringUtils.isBlank(authHeader)) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.access_denied_title), ms.get(MIdentityAccess.auth_required_detail));
        }

        return authTokenService.decodeFromAuthHeader(authHeader);
    }

    // ========================================
    // Session Validation
    // ========================================

    /**
     * Retrieves and validates an active session for the given token details and expected user type.
     * Performs comprehensive validation including:
     * - Token presence and session ID
     * - User type matching
     * - Session existence in database
     * - Session active status
     * - Session expiry
     * - Secret key matching
     *
     * @param details          the decoded access token details
     * @param expectedUserType the expected user type (STAFF or PATIENT)
     * @return the validated active session entity
     * @throws HttpException if any validation fails
     */
    public LoginSessionEntity getActiveSessionOrThrow(AccessTokenDetails details, UserType expectedUserType) {
        // Token must carry a session ID (DB session primary key)
        if (details == null || details.getSessionId() == null) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.session_invalid_title), ms.get(MIdentityAccess.session_not_found_detail));
        }

        // Verify user type matches expected
        if (!isUserTypeMatch(details, expectedUserType)) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.session_invalid_title), ms.get(MIdentityAccess.session_type_invalid_detail));
        }

        // Fetch session row
        LoginSessionEntity session = sessionRepo.findById(details.getSessionId()).orElseThrow(() -> HttpException.unauthorized(ms.get(MIdentityAccess.session_invalid_title), ms.get(MIdentityAccess.session_not_found_detail)));

        // Verify session user type matches expected
        if (!expectedUserType.equals(session.getUserType())) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.session_invalid_title), ms.get(MIdentityAccess.session_type_invalid_detail));
        }

        // Must be active and not already logged out
        if (Boolean.FALSE.equals(session.getIsActive()) || session.getLogoutAt() != null) {
            // Provide specific message based on logout reason
            String detailMessage = getLogoutReasonMessage(session.getLogoutReason());
            throw HttpException.unauthorized(ms.get(MIdentityAccess.session_expired_title), detailMessage);
        }

        // Verify expiry if TTL is set
        LocalDateTime now = LocalDateTime.now();
        if (session.getExpiresAt() != null && !session.getExpiresAt().isAfter(now)) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.session_expired_title), ms.get(MIdentityAccess.session_expired_detail));
        }

        // Confirm token session secret matches DB secret_key if present
        if (StringUtils.isNotBlank(details.getSessionSecretKey()) && !StringUtils.equals(details.getSessionSecretKey(), session.getSecretKey())) {
            throw HttpException.unauthorized(ms.get(MIdentityAccess.session_invalid_title), ms.get(MIdentityAccess.session_mismatch_detail));
        }

        return session;
    }

    /**
     * Checks if the token details match the expected user type.
     */
    private boolean isUserTypeMatch(AccessTokenDetails details, UserType expectedUserType) {
        if (expectedUserType == UserType.STAFF) {
            return details.isStaff();
        } else if (expectedUserType == UserType.PATIENT) {
            return details.isPatient();
        }
        return false;
    }

    // ========================================
    // Session Creation
    // ========================================

    /**
     * Creates a base login session entity with common fields initialized.
     * The caller is responsible for setting user-type specific fields:
     * - userType, staffId, patientId, identifier
     *
     * @param metadata    the request metadata for IP and User-Agent
     * @param sessionTtl the session time-to-live duration (uses DEFAULT_SESSION_TTL if null)
     * @return a new LoginSessionEntity with common fields populated
     */
    public LoginSessionEntity createBaseSession(RequestMetadata metadata, Duration sessionTtl) {
        LocalDateTime now = LocalDateTime.now();

        // Use default TTL if not provided (security: sessions should always expire)
        Duration effectiveTtl = sessionTtl != null ? sessionTtl : DEFAULT_SESSION_TTL;

        LoginSessionEntity session = new LoginSessionEntity();
        session.setSecretKey(uidService.generateUID());
        session.setLoginAt(now);
        session.setExpiresAt(now.plus(effectiveTtl));
        session.setLogoutAt(null);
        if (metadata != null) {
            session.setIpAddress(metadata.getIpAddress());
            session.setUserAgent(metadata.getUserAgent());
        }
        session.setIsActive(true);

        return session;
    }

    /**
     * Persists a login session entity to the database.
     *
     * @param session the session entity to save
     * @return the saved session entity with generated ID
     */
    public LoginSessionEntity saveSession(LoginSessionEntity session) {
        return sessionRepo.save(session);
    }

    // ========================================
    // Session Logout
    // ========================================

    /**
     * Logs out a single session by deactivating it and stamping the logout time.
     *
     * @param session the session entity to logout
     * @return the updated session entity
     */
    @SuppressWarnings("UnusedReturnValue")
    public LoginSessionEntity logoutSession(LoginSessionEntity session, LogoutReason reason) {
        session.setIsActive(false);
        session.setLogoutAt(LocalDateTime.now());
        session.setLogoutReason(reason);
        return sessionRepo.save(session);
    }

    /**
     * Logs out the current session based on the Authorization header.
     * Validates the session before logging out.
     *
     * @param request          the HTTP servlet request
     * @param expectedUserType the expected user type for the session
     */
    public void logoutCurrentSession(HttpServletRequest request, UserType expectedUserType) {
        AccessTokenDetails details = decodeFromAuthHeader(request);
        LoginSessionEntity session = getActiveSessionOrThrow(details, expectedUserType);
        logoutSession(session, LogoutReason.USER_LOGOUT);
    }

    /**
     * Bulk-deactivates all active sessions for a user (staff or patient).
     *
     * @param userType the type of user (STAFF or PATIENT)
     * @param userId   the user ID (staffId for STAFF, patientId for PATIENT)
     */
    public void logoutAllActiveSessionsForUser(UserType userType, Long userId) {
        logoutAllActiveSessionsForUser(userType, userId, LogoutReason.LOGGED_IN_ELSEWHERE);
    }

    /**
     * Bulk-deactivates all active sessions for a user (staff or patient) with a specific reason.
     *
     * @param userType the type of user (STAFF or PATIENT)
     * @param userId   the user ID (staffId for STAFF, patientId for PATIENT)
     * @param reason   the reason for logging out the sessions
     */
    public void logoutAllActiveSessionsForUser(UserType userType, Long userId, LogoutReason reason) {
        LocalDateTime now = LocalDateTime.now();
        sessionRepo.bulkDeactivateActiveSessions(userType, userId, now, reason);
    }

    /**
     * Returns an appropriate error message based on the logout reason.
     *
     * @param reason the logout reason from the session
     * @return the appropriate user-facing error message
     */
    private String getLogoutReasonMessage(LogoutReason reason) {
        if (reason == null) {
            return ms.get(MIdentityAccess.session_inactive_detail);
        }
        return switch (reason) {
            case LOGGED_IN_ELSEWHERE -> ms.get(MIdentityAccess.session_logged_out_elsewhere_detail);
            case ADMIN_TERMINATED, USER_LOGOUT, SESSION_EXPIRED -> ms.get(MIdentityAccess.session_inactive_detail);
            case SECURITY_INVALIDATION -> ms.get(MIdentityAccess.session_mismatch_detail);
        };
    }
}
