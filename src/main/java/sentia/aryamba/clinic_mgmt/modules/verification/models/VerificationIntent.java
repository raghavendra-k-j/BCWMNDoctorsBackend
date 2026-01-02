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
    ;


    public boolean isEmailVerification() {
        return this == VERIFY_EMAIL || this == UPDATE_EMAIL;
    }

}
