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
     * Cooldown in seconds before resend can be attempted for account-setup OTP.
     */
    public static final String OTP_RESEND_COOLDOWN_SECONDS = "account-setup.otp-resend-cooldown-seconds";
}
