package sentia.aryamba.clinic_mgmt.modules.session.constants;

public class AuthCommonConst {
    // Verification Configuration
    public static final String KEY_ONBOARDING_PHONE_VERIFICATION_ENABLED = "onboarding.phone-verification.enabled";
    public static final String KEY_ONBOARDING_PHONE_VERIFICATION_REQUIRED = "onboarding.phone-verification.required";
    public static final String KEY_ONBOARDING_EMAIL_VERIFICATION_ENABLED = "onboarding.email-verification.enabled";
    public static final String KEY_ONBOARDING_EMAIL_VERIFICATION_REQUIRED = "onboarding.email-verification.required";

    // Token Configuration
    public static final String KEY_ONBOARDING_TOKEN_EXPIRY_MINUTES = "onboarding.token-expiry-minutes";

    // Delivery Channels Configuration
    public static final String KEY_STAFF_ONBOARDING_DELIVERY_CHANNELS = "onboarding.staff.delivery-channels";
    public static final String KEY_PATIENT_ONBOARDING_DELIVERY_CHANNELS = "onboarding.patient.delivery-channels";

    // Email Template Configuration
    public static final String KEY_EMAIL_TEMPLATE_STAFF_ONBOARDING = "onboarding.email-template.staff";
    public static final String KEY_EMAIL_TEMPLATE_PATIENT_ONBOARDING = "onboarding.email-template.patient";

    // Password Reset Configuration
    public static final String KEY_PASSWORD_RESET_SUPPORT_EMAIL = "password-reset.support.email";
    public static final String KEY_PASSWORD_RESET_SUPPORT_SMS = "password-reset.support.sms";
    public static final String KEY_PASSWORD_RESET_SUPPORT_WHATSAPP = "password-reset.support.whatsapp";

    // Verification Rate Limits
    public static final String KEY_VERIFICATION_RATE_LIMIT_WINDOW_MINUTES = "verification.rate-limit.window-minutes";
    public static final String KEY_VERIFICATION_MAX_ATTEMPTS = "verification.rate-limit.max-attempts";
    public static final String KEY_VERIFICATION_EXPIRY_MINUTES = "verification.expiry-minutes";
    public static final String KEY_VERIFICATION_OTP_LENGTH = "verification.otp-length";

    // Profile Picture Configuration
    public static final String KEY_STAFF_PROFILE_PICTURE_ENABLED = "onboarding.profile-picture.enabled.staff";
    public static final String KEY_STAFF_PROFILE_PICTURE_REQUIRED = "onboarding.profile-picture.required.staff";
    public static final String KEY_PATIENT_PROFILE_PICTURE_ENABLED = "onboarding.profile-picture.enabled.patient";
    public static final String KEY_PATIENT_PROFILE_PICTURE_REQUIRED = "onboarding.profile-picture.required.patient";

    // Doctor Profile Configuration
    public static final String KEY_DOCTOR_PROFILE_ENABLED = "onboarding.doctor-profile.enabled";
    public static final String KEY_DOCTOR_PROFILE_REQUIRED = "onboarding.doctor-profile.required";
}