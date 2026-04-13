package sentia.aryamba.clinic_mgmt.modules.authentication.constants;

/**
 * Stable application error codes used by the authentication/session flows.
 */
public final class AuthErrorCodes {

    private AuthErrorCodes() {
    }

    public static final String SESSION_TIMEOUT = "SESSION_TIMEOUT";
    public static final String SESSION_LOGGED_IN_ELSEWHERE = "SESSION_LOGGED_IN_ELSEWHERE";
    public static final String SESSION_ENDED = "SESSION_ENDED";
}
