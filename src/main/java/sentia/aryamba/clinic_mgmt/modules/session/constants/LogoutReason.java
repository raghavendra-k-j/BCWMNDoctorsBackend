package sentia.aryamba.clinic_mgmt.modules.session.constants;

import lombok.Getter;

/**
 * Enum representing the reason why a login session was terminated.
 * Used to provide specific error messages when a user tries to use an invalid session.
 */
@Getter
public enum LogoutReason {

    /**
     * User explicitly logged out from this session (e.g., clicked logout button).
     */
    USER_LOGOUT("USER_LOGOUT"),

    /**
     * Session was invalidated because the user logged in from another device/browser.
     * This happens when the system is configured to allow only one active session per user.
     */
    LOGGED_IN_ELSEWHERE("LOGGED_IN_ELSEWHERE"),

    /**
     * Session was terminated by an administrator.
     */
    ADMIN_TERMINATED("ADMIN_TERMINATED"),

    /**
     * Session expired due to inactivity (reached the TTL limit).
     * Note: This is typically detected by checking expiresAt, not by this field.
     */
    SESSION_EXPIRED("SESSION_EXPIRED"),

    /**
     * Session was invalidated for security reasons (e.g., password change, security breach).
     */
    SECURITY_INVALIDATION("SECURITY_INVALIDATION");

    private final String value;

    LogoutReason(String value) {
        this.value = value;
    }

    public static LogoutReason fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (LogoutReason reason : values()) {
            if (reason.value.equals(value)) {
                return reason;
            }
        }
        return null;
    }
}
