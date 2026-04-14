package sentia.aryamba.clinic_mgmt.modules.accountsetup.constants;

/**
 * Stores config keys used by account setup business rules.
 * Centralizes key names for verification requirements by user type.
 */
public class AccountSetupKeys {

    /**
     * Whether staff must verify email during account setup.
     */
    public static final String STAFF_MUST_VERIFY_EMAIL = "account-setup.staff-must-verify-email";

    /**
     * Whether staff must verify phone during account setup.
     */
    public static final String STAFF_MUST_VERIFY_PHONE = "account-setup.staff-must-verify-phone";

    /**
     * Whether patients must verify email during account setup.
     */
    public static final String PATIENT_MUST_VERIFY_EMAIL = "account-setup.patient-must-verify-email";

    /**
     * Whether patients must verify phone during account setup.
     */
    public static final String PATIENT_MUST_VERIFY_PHONE = "account-setup.patient-must-verify-phone";

    /**
     * Whether staff may edit an existing secondary email during account setup.
     */
    public static final String STAFF_SECONDARY_EMAIL_EDIT_ALLOWED = "account-setup.staff-secondary-email-edit-allowed";

    /**
     * Whether staff may edit an existing secondary phone during account setup.
     */
    public static final String STAFF_SECONDARY_PHONE_EDIT_ALLOWED = "account-setup.staff-secondary-phone-edit-allowed";

    /**
     * Whether patients may edit an existing secondary email during account setup.
     */
    public static final String PATIENT_SECONDARY_EMAIL_EDIT_ALLOWED = "account-setup.patient-secondary-email-edit-allowed";

    /**
     * Whether patients may edit an existing secondary phone during account setup.
     */
    public static final String PATIENT_SECONDARY_PHONE_EDIT_ALLOWED = "account-setup.patient-secondary-phone-edit-allowed";

    /**
     * Cooldown in seconds before resend can be attempted for account-setup OTP.
     */
    public static final String OTP_RESEND_COOLDOWN_SECONDS = "account-setup.otp-resend-cooldown-seconds";

    /**
     * Default phone verification channel for staff during account setup.
     * Must be a mobile channel (SMS or WHATSAPP), not EMAIL.
     */
    public static final String STAFF_DEFAULT_PHONE_VERIFICATION_CHANNEL = "account-setup.staff-default-phone-verification-channel";

    /**
     * Default phone verification channel for patients during account setup.
     * Must be a mobile channel (SMS or WHATSAPP), not EMAIL.
     */
    public static final String PATIENT_DEFAULT_PHONE_VERIFICATION_CHANNEL = "account-setup.patient-default-phone-verification-channel";

    /**
     * Maximum number of retry attempts allowed for OTP verification.
     */
    public static final String OTP_MAX_RETRY_ATTEMPTS = "account-setup.otp-max-retry-attempts";

    /**
     * Account setup session expiry time in minutes.
     */
    public static final String ACCOUNT_SETUP_SESSION_EXPIRY_MINUTES = "account-setup.session-expiry-minutes";

    /**
     * OTP code expiry time in minutes.
     */
    public static final String ACCOUNT_SETUP_OTP_CODE_EXPIRY_MINUTES = "account-setup.otp-code-expiry-minutes";

    /**
     * JSON policy containing hourly and daily quotas for account-setup initiation.
     */
    public static final String INIT_RATE_LIMIT_POLICY = "account-setup.init.rate-limit-policy";

    /**
     * JSON policy containing block escalation rules for account-setup initiation.
     */
    public static final String INIT_BACKOFF_POLICY = "account-setup.init.backoff-policy";

    /**
     * JSON policy containing hourly and daily quotas for OTP initialization.
     */
    public static final String VERIFICATION_INIT_RATE_LIMIT_POLICY = "account-setup.verification-init.rate-limit-policy";

    /**
     * JSON policy containing block escalation rules for OTP initialization.
     */
    public static final String VERIFICATION_INIT_BACKOFF_POLICY = "account-setup.verification-init.backoff-policy";

    /**
     * JSON policy containing hourly and daily quotas for OTP resend requests.
     */
    public static final String VERIFICATION_RESEND_RATE_LIMIT_POLICY = "account-setup.verification-resend.rate-limit-policy";

    /**
     * JSON policy containing block escalation rules for OTP resend requests.
     */
    public static final String VERIFICATION_RESEND_BACKOFF_POLICY = "account-setup.verification-resend.backoff-policy";
}
