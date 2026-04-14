package sentia.aryamba.clinic_mgmt.modules.authentication.constants;

/**
 * Configuration keys for authentication business rules.
 */
public final class AuthConfigKeys {

    private AuthConfigKeys() {
    }

    //#region Session Configuration

    /**
     * Session expiry time in minutes for staff logins.
     * Purpose: Controls how long a staff login session remains valid before re-authentication is required.
     * Example: 720 -> Staff sessions expire 12 hours after login.
     */
    public static final String AUTH_STAFF_SESSION_TTL_MINUTES = "auth.staff.session-ttl-minutes";

    /**
     * Session expiry time in minutes for patient logins.
     * Purpose: Controls how long a patient login session remains valid before re-authentication is required.
     * Example: 1440 -> Patient sessions expire 24 hours after login.
     */
    public static final String AUTH_PATIENT_SESSION_TTL_MINUTES = "auth.patient.session-ttl-minutes";

    //#endregion
}
