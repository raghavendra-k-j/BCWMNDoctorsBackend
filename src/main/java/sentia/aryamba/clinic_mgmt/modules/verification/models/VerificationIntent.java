package sentia.aryamba.clinic_mgmt.modules.verification.models;

/**
 * Intent/purpose of a verification request.
 */
public enum VerificationIntent {

    /**
     * Verifying existing email address of the user
     */
    EXISTING_EMAIL_VERIFICATION,

    /**
     * Verifying new email address of the user
     */
    NEW_EMAIL_VERIFICATION,

    /**
     * Verifying existing phone number of the user
     */
    EXISTING_PHONE_VERIFICATION,

    /**
     * Verifying new phone number of the user
     */
    NEW_PHONE_VERIFICATION,;


    public boolean isEmailVerification() {
        return this == EXISTING_EMAIL_VERIFICATION || this == NEW_EMAIL_VERIFICATION;
    }

    public boolean isPhoneVerification() {
        return this == EXISTING_PHONE_VERIFICATION || this == NEW_PHONE_VERIFICATION;
    }

}
