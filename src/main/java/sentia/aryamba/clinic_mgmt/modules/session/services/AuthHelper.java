package sentia.aryamba.clinic_mgmt.modules.session.services;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.AuthConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.security.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.AccessTokenDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.LogoutReason;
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

    //#region Password Validation

    /**
     * Validates the provided raw password against the stored hash value.
     * Returns true if it matches the hash or is a valid master password.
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
     * Checks if the given password matches the configured system master password.
     * Returns false if master password support is disabled in the configuration.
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
    //#endregion

    //#region Token Extraction

    /**
     * Extracts and decodes the JWT access token from the Authorization header.
     * Throws an unauthorized exception if the header is missing or invalid.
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
    //#endregion

    //#region Session Validation

    /**
     * Retrieves and validates an active session for the specific user type.
     * Throws an exception if the session is expired, inactive, or mismatched.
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
     * Verifies if the user type in the token matches the expected user type.
     * Supports specific checks for both staff and patient user categories.
     */
    private boolean isUserTypeMatch(AccessTokenDetails details, UserType expectedUserType) {
        if (expectedUserType == UserType.STAFF) {
            return UserType.STAFF.equals(details.getUserType());
        } else if (expectedUserType == UserType.PATIENT) {
            return UserType.PATIENT.equals(details.getUserType());
        }
        return false;
    }
    //#endregion

    //#region Session Creation

    /**
     * Initializes a new login session entity with common default properties.
     * Sets up the session secret key, login time, and calculated expiry date.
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
     * Persists the provided login session entity into the database repository.
     * Returns the saved entity which includes the generated primary key.
     */
    public LoginSessionEntity saveSession(LoginSessionEntity session) {
        return sessionRepo.save(session);
    }
    //#endregion

    //#region Session Logout

    /**
     * Deactivates a specific login session and records the logout timestamp.
     * Saves the logout reason and updates the session status in the database.
     */
    @SuppressWarnings("UnusedReturnValue")
    public LoginSessionEntity persistLogout(LoginSessionEntity session, LogoutReason reason) {
        session.setIsActive(false);
        session.setLogoutAt(LocalDateTime.now());
        session.setLogoutReason(reason);
        return sessionRepo.save(session);
    }

    /**
     * Logs out all active sessions for a user with a default conflict reason.
     * Typically used when a user logs in from a new device or location.
     */
    public void logoutAllActiveSessionsForUser(UserType userType, Long userId, String patientId) {
        logoutAllActiveSessionsForUser(userType, userId, patientId, LogoutReason.LOGGED_IN_ELSEWHERE);
    }

    /**
     * Performs a bulk deactivation of all active sessions for a specific user.
     * Updates the database with the provided logout reason and current time.
     */
    public void logoutAllActiveSessionsForUser(UserType userType, Long userId, String patientId, LogoutReason reason) {
        LocalDateTime now = LocalDateTime.now();
        sessionRepo.bulkDeactivateActiveSessions(userType, userId, patientId, now, reason);
    }

    /**
     * Returns a localized error message based on the provided logout reason.
     * Maps reason codes to user-friendly messages for identity access errors.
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
    //#endregion
}
