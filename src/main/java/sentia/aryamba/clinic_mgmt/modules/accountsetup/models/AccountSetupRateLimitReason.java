package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

/**
 * Explains why a request was rejected by the account-setup limiter.
 */
public enum AccountSetupRateLimitReason {
    ACTIVE_BLOCK,
    HOURLY_LIMIT,
    DAILY_LIMIT
}
