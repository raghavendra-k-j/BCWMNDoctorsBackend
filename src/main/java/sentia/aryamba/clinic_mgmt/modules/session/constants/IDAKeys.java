package sentia.aryamba.clinic_mgmt.modules.session.constants;

/**
 * Registry for configuration keys governing User Identity and Access.
 * * Identity: Handles user lifecycle, verification, and account setup.
 * Access: Handles security, authentication recovery, and rate limiting.
 */
public final class IDAKeys {


    private IDAKeys() {
        // Private constructor to prevent instantiation
    }


    //#region OTP Length Configuration

    /** Number of digits in email verification OTP. Default: 6 */
    public static final String EMAIL_OTP_LENGTH = "email-verification.otp-length";

    /** Number of digits in phone verification OTP. Default: 6 */
    public static final String PHONE_OTP_LENGTH = "phone-verification.otp-length";

    //#endregion


    //#region Staff Email Verification

    /** Whether email verification is available for staff. Default: true */
    public static final String STAFF_EMAIL_VERIFICATION_ENABLED = "staff.email-verification.enabled";

    /** Whether email verification is mandatory for staff. Default: false */
    public static final String STAFF_EMAIL_VERIFICATION_REQUIRED = "staff.email-verification.required";

    //#endregion


    //#region Patient Email Verification

    /** Whether email verification is available for patients. Default: true */
    public static final String PATIENT_EMAIL_VERIFICATION_ENABLED = "patient.email-verification.enabled";

    /** Whether email verification is mandatory for patients. Default: false */
    public static final String PATIENT_EMAIL_VERIFICATION_REQUIRED = "patient.email-verification.required";

    //#endregion


    //#region Staff Phone Verification

    /** Whether phone verification is available for staff. Default: true */
    public static final String STAFF_PHONE_VERIFICATION_ENABLED = "staff.phone-verification.enabled";

    /** Whether phone verification is mandatory for staff. Default: false */
    public static final String STAFF_PHONE_VERIFICATION_REQUIRED = "staff.phone-verification.required";

    /** Default OTP delivery channel for staff (SMS or WHATSAPP). Default: SMS */
    public static final String STAFF_PHONE_VERIFICATION_DEFAULT_OTP_CHANNEL = "staff.phone-verification.default-otp-channel";

    /** List of available OTP channels for staff. Default: [SMS, WHATSAPP] */
    public static final String STAFF_PHONE_VERIFICATION_OTP_CHANNELS = "staff.phone-verification.otp-channels";

    //#endregion


    //#region Patient Phone Verification

    /** Whether phone verification is available for patients. Default: true */
    public static final String PATIENT_PHONE_VERIFICATION_ENABLED = "patient.phone-verification.enabled";

    /** Whether phone verification is mandatory for patients. Default: false */
    public static final String PATIENT_PHONE_VERIFICATION_REQUIRED = "patient.phone-verification.required";

    /** Default OTP delivery channel for patients (SMS or WHATSAPP). Default: SMS */
    public static final String PATIENT_PHONE_VERIFICATION_DEFAULT_OTP_CHANNEL = "patient.phone-verification.default-otp-channel";

    /** List of available OTP channels for patients. Default: [SMS, WHATSAPP] */
    public static final String PATIENT_PHONE_VERIFICATION_OTP_CHANNELS = "patient.phone-verification.otp-channels";

    //#endregion


    //#region Consent Document

    /** Staff terms & conditions document. Format: {"url": "...", "version": 1} */
    public static final String STAFF_CONSENT_DOCUMENT = "staff.consent.document";

    /** Patient terms & conditions document. Format: {"url": "...", "version": 1} */
    public static final String PATIENT_CONSENT_DOCUMENT = "patient.consent.document";

    //#endregion


    //#region Profile Picture & Document Limits

    /** Max file size for patient profile picture in bytes. Default: 5MB */
    public static final String PATIENT_PROFILE_PICTURE_MAX_FILE_SIZE_BYTES = "patient.profile-picture.max-file-size-bytes";

    /** Max file size for staff profile picture in bytes. Default: 5MB */
    public static final String STAFF_PROFILE_PICTURE_MAX_FILE_SIZE_BYTES = "staff.profile-picture.max-file-size-bytes";

    /** Max file size for doctor registration certificate in bytes. Default: 10MB */
    public static final String DOCTOR_CERTIFICATE_MAX_FILE_SIZE_BYTES = "staff.doctor-profile.registration-certificate-max-file-size-bytes";

    /** Max file size for doctor digital signature in bytes. Default: 2MB */
    public static final String DOCTOR_SIGNATURE_MAX_FILE_SIZE_BYTES = "staff.doctor-profile.digital-signature-max-file-size-bytes";

    /** Aspect ratio for doctor signature. Format: {"width": 3.0, "height": 1.0} */
    public static final String DOCTOR_SIGNATURE_ASPECT_RATIO = "staff.doctor-profile.digital-signature-aspect-ratio";

    //#endregion


    //#region Doctor Profile Setup

    /** Whether doctor profile setup is available. Default: true */
    public static final String DOCTOR_PROFILE_SETUP_ENABLED = "staff.doctor-profile-setup.enabled";

    /** Whether doctor profile setup is mandatory. Default: true */
    public static final String DOCTOR_PROFILE_SETUP_REQUIRED = "staff.doctor-profile-setup.required";

    /** Whether registration certificate upload is required. Default: true */
    public static final String DOCTOR_PROFILE_SETUP_CERTIFICATE_REQUIRED = "staff.doctor-profile-setup.registration-certificate-required";

    /** Whether digital signature upload is required. Default: true */
    public static final String DOCTOR_PROFILE_SETUP_SIGNATURE_REQUIRED = "staff.doctor-profile-setup.digital-signature-required";

    //#endregion


    //#region Token Expiry Configuration

    /** Expiry time in minutes for initial account setup tokens. Default: 1440 (24 hours) */
    public static final String INIT_ACCOUNT_SETUP_TOKEN_EXPIRY_MINS = "token.init-account-setup-expiry-minutes";

    /** Expiry time in minutes for password reset tokens. Default: 30 */
    public static final String RESET_PASSWORD_TOKEN_EXPIRY_MINS = "token.reset-password-expiry-minutes";

    //#endregion


    //#region Email Verification Configuration

    /**
     * How long the overall email verification session remains valid.
     * After this time, the user must start a new verification.
     * Default: 30 minutes
     */
    public static final String EMAIL_VERIFICATION_SESSION_EXPIRY_MINS = "email-verification.session-expiry-minutes";

    /**
     * How long each individual OTP code is valid before it expires.
     * Default: 10 minutes
     */
    public static final String EMAIL_VERIFICATION_OTP_EXPIRY_MINS = "email-verification.otp-expiry-minutes";

    /**
     * Maximum number of OTPs that can be sent for a single verification session.
     * Once exceeded, user must start a new verification.
     * Default: 10
     */
    public static final String EMAIL_VERIFICATION_MAX_OTPS_PER_SESSION = "email-verification.max-otps-per-session";

    /**
     * Maximum wrong OTP attempts allowed per OTP code before it's invalidated.
     * Default: 3
     */
    public static final String EMAIL_VERIFICATION_MAX_VERIFY_ATTEMPTS_PER_OTP = "email-verification.max-verify-attempts-per-otp";

    /**
     * Rate limiting policy for verification session initiations.
     * Prevents users from creating excessive verification sessions (e.g., by page refresh).
     * <p>JSON format: {"windowMinutes": 60, "maxRequests": 10}</p>
     * <ul>
     *   <li>windowMinutes: Sliding window duration for rate limiting</li>
     *   <li>maxRequests: Maximum sessions allowed within the window</li>
     * </ul>
     * Defaults: windowMinutes=60, maxRequests=10
     */
    public static final String EMAIL_VERIFICATION_RATE_LIMIT_POLICY = "email-verification.rate-limit-policy";

    /**
     * Backoff policy for OTP resend timing.
     * Controls the delay between resend attempts with exponential growth.
     * <p>JSON format: {"fixedAttempts": 3, "fixedIntervalSeconds": 30, "exponentialBaseSeconds": 60, "exponentialMaxSeconds": 86400}</p>
     * <ul>
     *   <li>fixedAttempts: Number of initial OTPs using fixed delay</li>
     *   <li>fixedIntervalSeconds: Fixed delay for first N OTPs</li>
     *   <li>exponentialBaseSeconds: Base seconds for exponential growth after fixed phase</li>
     *   <li>exponentialMaxSeconds: Maximum delay cap (86400 = 24 hours)</li>
     * </ul>
     * Defaults: fixedAttempts=3, fixedIntervalSeconds=30, exponentialBaseSeconds=60, exponentialMaxSeconds=86400
     */
    public static final String EMAIL_VERIFICATION_BACKOFF_POLICY = "email-verification.backoff-policy";

    //#endregion


    //#region Phone Verification Configuration

    /**
     * How long an entire phone verification session is valid.
     * After this, user must start fresh.
     * Default: 20 minutes
     */
    public static final String PHONE_VERIFICATION_SESSION_EXPIRY_MINS = "phone-verification.session-expiry-minutes";

    /**
     * How long each individual OTP code is valid before it expires.
     * Default: 10 minutes
     */
    public static final String PHONE_VERIFICATION_OTP_EXPIRY_MINS = "phone-verification.otp-expiry-minutes";

    /**
     * Maximum number of OTPs that can be sent for a single verification session.
     * Once exceeded, user must start a new verification.
     * Default: 10
     */
    public static final String PHONE_VERIFICATION_MAX_OTPS_PER_SESSION = "phone-verification.max-otps-per-session";

    /**
     * Maximum wrong OTP attempts allowed per OTP code before it's invalidated.
     * Default: 3
     */
    public static final String PHONE_VERIFICATION_MAX_VERIFY_ATTEMPTS_PER_OTP = "phone-verification.max-verify-attempts-per-otp";

    /**
     * Rate limiting policy for verification session initiations.
     * Prevents users from creating excessive verification sessions.
     * <p>JSON format: {"windowMinutes": 60, "maxRequests": 10}</p>
     */
    public static final String PHONE_VERIFICATION_RATE_LIMIT_POLICY = "phone-verification.rate-limit-policy";

    /**
     * Backoff policy for OTP resend timing.
     * Controls the delay between resend attempts with exponential growth.
     * <p>JSON format: {"fixedAttempts": 3, "fixedIntervalSeconds": 30, "exponentialBaseSeconds": 60, "exponentialMaxSeconds": 86400}</p>
     */
    public static final String PHONE_VERIFICATION_BACKOFF_POLICY = "phone-verification.backoff-policy";

    //#endregion




    // ------------------- END OF NEW CONFIG KEYS -------------------



    /**
     * @deprecated Legacy configuration keys.
     * These are kept for backward compatibility with {@code IDAConfigurationHelper}.
     * For new code, use the keys above with {@code IDAConfigHelper}.
     * TODO: Migrate all usages from IDAConfigurationHelper to IDAConfigHelper, then remove these.
     */

    //#region Email and Phone OTP Expiry Minutes, Resend Policy
    public static final String EMAIL_VERIFICATION_SESSION_EXPIRY_MINUTES = "email-verification.session-expiry-minutes";
    public static final String EMAIL_OTP_EXPIRY_MINUTES = "email-verification.otp-expiry-minutes";

    public static final String PHONE_OTP_EXPIRY_MINUTES = "phone-verification.otp-expiry-minutes";
    public static final String EMAIL_OTP_RESEND_POLICY = "email-verification.otp-resend.policy";
    public static final String PHONE_OTP_RESEND_POLICY = "phone-verification.otp-resend.policy";
    //#endregion


    public static final String KEY_PHONE_VERIFICATION_OTP_RESENT_INTERVAL_SECONDS = "phone-verification.otp-resent-interval-seconds";

    //#region First Time Password Configuration
    public static final String KEY_FIRST_TIME_PASSWORD_EXPIRY_MINUTES = "first-time-password.expiry-minutes";
    //#endregion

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
    public static final String KEY_STAFF_PHONE_VERIFICATION_DEFAULT_OTP_CHANNEL = "staff.phone-verification.default-otp-channel";
    public static final String KEY_STAFF_PHONE_VERIFICATION_OTP_CHANNELS = "staff.phone-verification.otp-channels";
    //#endregion

    //#region Patient Verification Configuration
    public static final String KEY_PATIENT_EMAIL_VERIFICATION_ENABLED = "patient.email-verification.enabled";
    public static final String KEY_PATIENT_EMAIL_VERIFICATION_REQUIRED = "patient.email-verification.required";
    public static final String KEY_PATIENT_PHONE_VERIFICATION_ENABLED = "patient.phone-verification.enabled";
    public static final String KEY_PATIENT_PHONE_VERIFICATION_REQUIRED = "patient.phone-verification.required";
    public static final String KEY_PATIENT_PHONE_VERIFICATION_DEFAULT_OTP_CHANNEL = "patient.phone-verification.default-otp-channel";
    public static final String KEY_PATIENT_PHONE_VERIFICATION_OTP_CHANNELS = "patient.phone-verification.otp-channels";
    //#endregion

    //#region Staff Doctor Profile Configuration
    public static final String KEY_STAFF_DOCTOR_PROFILE_REGISTRATION_CERTIFICATE_REQUIRED = "staff.doctor-profile.registration-certificate-required";
    public static final String KEY_STAFF_DOCTOR_PROFILE_DIGITAL_SIGNATURE_REQUIRED = "staff.doctor-profile.digital-signature-required";
    //#endregion

    //#region Account Setup Configuration
    public static final String KEY_ACCOUNT_SETUP_TOKEN_EXPIRY_MINUTES = "account-setup.token-expiry-minutes";
    public static final String KEY_ACCOUNT_SETUP_STAFF_SUPPORTED_CHANNELS = "account-setup.staff.supported-channels";
    public static final String KEY_ACCOUNT_SETUP_STAFF_DEFAULT_CHANNELS = "account-setup.staff.default-channels";
    public static final String KEY_ACCOUNT_SETUP_PATIENT_SUPPORTED_CHANNELS = "account-setup.patient.delivery-channels";
    public static final String KEY_ACCOUNT_SETUP_PATIENT_DEFAULT_CHANNELS = "account-setup.patient.delivery-channels";
    public static final String KEY_ACCOUNT_SETUP_STAFF_EMAIL_TEMPLATE = "account-setup.staff.email-template";
    public static final String KEY_ACCOUNT_SETUP_STAFF_SMS_TEMPLATE = "account-setup.staff.sms-template";
    public static final String KEY_ACCOUNT_SETUP_STAFF_WHATSAPP_TEMPLATE = "account-setup.staff.whatsapp-template";
    public static final String KEY_ACCOUNT_SETUP_PATIENT_EMAIL_TEMPLATE = "account-setup.patient.email-template";
    public static final String KEY_ACCOUNT_SETUP_PATIENT_SMS_TEMPLATE = "account-setup.patient.sms-template";
    public static final String KEY_ACCOUNT_SETUP_PATIENT_WHATSAPP_TEMPLATE = "account-setup.patient.whatsapp-template";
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