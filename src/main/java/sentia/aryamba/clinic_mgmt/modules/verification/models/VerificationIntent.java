package sentia.aryamba.clinic_mgmt.modules.verification.models;

/**
 * Intent/purpose of a verification request.
 */
public enum VerificationIntent {

    /**
     * Verifying existing email address of the user
     */
    VERIFY_EMAIL,

    /**
     * Update Email Address or Add New Email Address for the user
     */
    UPDATE_EMAIL,

    /**
     * Verifying existing phone number of the user
     */
    VERIFY_PHONE,

    /**
     * Update Phone Number or Add New Phone Number for the user
     */
    UPDATE_PHONE,
    FORGET_PASSWORD,
    TWO_FACTOR_VERIFY
    ;


    public boolean isEmailVerification() {
        return this == VERIFY_EMAIL || this == UPDATE_EMAIL;
    }

    public boolean isPhoneVerification() {
        return this == VERIFY_PHONE || this == UPDATE_PHONE;
    }

}
