package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

/**
 * Protected account-setup actions that can consume rate-limit budget.
 */
public enum AccountSetupRateLimitAction {
    INIT,
    VERIFICATION_INIT,
    VERIFICATION_RESEND
}
