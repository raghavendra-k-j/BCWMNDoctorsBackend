package sentia.aryamba.clinic_mgmt.modules.accountsetup.constants;

/**
 * Table and column names for account-setup rate-limit state persistence.
 */
public final class AccountSetupRateLimitStateConst {

    public static final String TBL_ACCOUNT_SETUP_RATE_LIMIT_STATE = "account_setup_rate_limit_state";

    public static final String COL_ACCOUNT_SETUP_RATE_LIMIT_STATE_ID = "account_setup_rate_limit_state_id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_ACTION_TYPE = "action_type";
    public static final String COL_KEY_TYPE = "key_type";
    public static final String COL_KEY_HASH = "key_hash";
    public static final String COL_HOUR_WINDOW_STARTED_AT = "hour_window_started_at";
    public static final String COL_HOUR_COUNT = "hour_count";
    public static final String COL_DAY_WINDOW_STARTED_AT = "day_window_started_at";
    public static final String COL_DAY_COUNT = "day_count";
    public static final String COL_BLOCK_LEVEL = "block_level";
    public static final String COL_BLOCKED_UNTIL = "blocked_until";

    private AccountSetupRateLimitStateConst() {
    }
}
