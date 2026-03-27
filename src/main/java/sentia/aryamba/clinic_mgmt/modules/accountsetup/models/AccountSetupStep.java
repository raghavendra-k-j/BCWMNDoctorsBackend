package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

public enum AccountSetupStep {
    PRIMARY_VERIFICATION,
    SECONDARY_VERIFICATION,
    PASSWORD_SETUP,
    DOCTOR_PROFILE_SETUP,
    COMPLETED;

    public boolean isVerificationStep() {
        return this == PRIMARY_VERIFICATION || this == SECONDARY_VERIFICATION;
    }
}
