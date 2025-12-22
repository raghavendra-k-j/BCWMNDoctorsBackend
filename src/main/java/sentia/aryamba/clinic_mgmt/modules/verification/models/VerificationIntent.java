package sentia.aryamba.clinic_mgmt.modules.verification.models;

/**
 * The purpose/intent of a verification request.
 */
public enum VerificationIntent {
    /**
     * Password reset verification
     */
    PASSWORD_RESET,
    /**
     * Email address verification
     */
    EMAIL_VERIFICATION,
    /**
     * Phone number verification
     */
    PHONE_VERIFICATION
}