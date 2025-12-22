package sentia.aryamba.clinic_mgmt.modules.session.constants;

/**
 * Registry for configuration keys governing User Identity and Access.
 * * Identity: Handles user lifecycle, verification, and account setup.
 * Access: Handles security, authentication recovery, and rate limiting.
 */
public final class IdentityAccessKeys {

    private IdentityAccessKeys() {
    }

    //#region Verification Templates
    public static final String KEY_EMAIL_VERIFICATION_TEMPLATE = "email-verification.template";
    public static final String KEY_SMS_VERIFICATION_TEMPLATE = "phone-verification.template";
    public static final String KEY_WHATSAPP_VERIFICATION_TEMPLATE = "phone-verification.whatsapp-template";
    //#endregion

    //#region Staff Verification Configuration
    public static final String KEY_STAFF_EMAIL_VERIFICATION_ENABLED = "staff.email-verification.enabled";
    public static final String KEY_STAFF_EMAIL_VERIFICATION_REQUIRED = "staff.email-verification.required";
    public static final String KEY_STAFF_PHONE_VERIFICATION_ENABLED = "staff.phone-verification.enabled";
    public static final String KEY_STAFF_PHONE_VERIFICATION_REQUIRED = "staff.phone-verification.required";
    public static final String KEY_STAFF_PHONE_VERIFICATION_OTP_CHANNELS = "staff.phone-verification.otp-channels";
    //#endregion

    //#region Patient Verification Configuration
    public static final String KEY_PATIENT_EMAIL_VERIFICATION_ENABLED = "patient.email-verification.enabled";
    public static final String KEY_PATIENT_EMAIL_VERIFICATION_REQUIRED = "patient.email-verification.required";
    public static final String KEY_PATIENT_PHONE_VERIFICATION_ENABLED = "patient.phone-verification.enabled";
    public static final String KEY_PATIENT_PHONE_VERIFICATION_REQUIRED = "patient.phone-verification.required";
    public static final String KEY_PATIENT_PHONE_VERIFICATION_OTP_CHANNELS = "patient.phone-verification.otp-channels";
    //#endregion

    //#region Staff Doctor Profile Configuration
    public static final String KEY_STAFF_DOCTOR_PROFILE_SETUP_ENABLED = "staff.doctor-profile-setup.enabled";
    public static final String KEY_STAFF_DOCTOR_PROFILE_SETUP_REQUIRED = "staff.doctor-profile-setup.required";
    //#endregion

    //#region Account Setup Configuration
    public static final String KEY_ACCOUNT_SETUP_TOKEN_EXPIRY_MINUTES = "account-setup.token-expiry-minutes";
    public static final String KEY_ACCOUNT_SETUP_STAFF_DELIVERY_CHANNELS = "account-setup.staff.delivery-channels";
    public static final String KEY_ACCOUNT_SETUP_PATIENT_DELIVERY_CHANNELS = "account-setup.patient.delivery-channels";
    public static final String KEY_ACCOUNT_SETUP_EMAIL_TEMPLATE = "account-setup.email-template";
    public static final String KEY_ACCOUNT_SETUP_SMS_TEMPLATE = "account-setup.sms-template";
    public static final String KEY_ACCOUNT_SETUP_WHATSAPP_TEMPLATE = "account-setup.whatsapp-template";
    //#endregion


    //#region Identity Verification Configuration
    public static final String KEY_IDENTITY_VERIFICATION_RATE_LIMIT_WINDOW_MINUTES = "identity.verification.rate-limit-window-minutes";
    public static final String KEY_IDENTITY_VERIFICATION_RATE_LIMIT_MAX_REQUESTS = "identity.verification.rate-limit-max-requests";
    public static final String KEY_IDENTITY_VERIFICATION_OTP_MAX_INPUT_ATTEMPTS = "identity.verification.otp-max-input-attempts";
    public static final String KEY_IDENTITY_VERIFICATION_OTP_EXPIRY_MINUTES = "identity.verification.otp-expiry-minutes";
    //#endregion

    //#region Password Reset Configuration
    public static final String KEY_PASSWORD_RESET_DELIVERY_CHANNELS = "password-reset.delivery-channels";
    public static final String KEY_PASSWORD_RESET_RATE_LIMIT_WINDOW_MINUTES = "password-reset.rate-limit-window-minutes";
    public static final String KEY_PASSWORD_RESET_RATE_LIMIT_MAX_REQUESTS = "password-reset.rate-limit-max-requests";
    public static final String KEY_PASSWORD_RESET_OTP_MAX_INPUT_ATTEMPTS = "password-reset.otp-max-input-attempts";
    public static final String KEY_PASSWORD_RESET_OTP_EXPIRY_MINUTES = "password-reset.otp-expiry-minutes";
    public static final String KEY_PASSWORD_RESET_EMAIL_TEMPLATE = "password-reset.email-template";
    public static final String KEY_PASSWORD_RESET_SMS_TEMPLATE = "password-reset.sms-template";
    public static final String KEY_PASSWORD_RESET_WHATSAPP_TEMPLATE = "password-reset.whatsapp-template";
    //#endregion
}