CREATE TABLE account_setup_rate_limit_state (
    account_setup_rate_limit_state_id VARCHAR(32) PRIMARY KEY COMMENT 'Primary key for the account setup rate-limit state row.',
    facility_id BIGINT NOT NULL COMMENT 'Facility to which this rate-limit bucket belongs.',
    action_type VARCHAR(64) NOT NULL COMMENT 'Protected account-setup action such as INIT, VERIFICATION_INIT, or VERIFICATION_RESEND.',
    key_type VARCHAR(32) NOT NULL COMMENT 'Scope type used for limiting, such as IP or FINGERPRINT.',
    key_hash CHAR(64) NOT NULL COMMENT 'SHA-256 hash of the normalized scope key so raw IP and user-agent values are not stored.',
    hour_window_started_at DATETIME NOT NULL COMMENT 'Start time of the current fixed one-hour counting window.',
    hour_count INT NOT NULL DEFAULT 0 COMMENT 'Number of allowed requests recorded in the current hourly window.',
    day_window_started_at DATETIME NOT NULL COMMENT 'Start time of the current fixed one-day counting window.',
    day_count INT NOT NULL DEFAULT 0 COMMENT 'Number of allowed requests recorded in the current daily window.',
    block_level INT NOT NULL DEFAULT 0 COMMENT 'Escalation level used to calculate the next backoff duration after repeated limit breaches.',
    blocked_until DATETIME NULL COMMENT 'If set, requests for this bucket are blocked until this time.',
    created_at DATETIME NOT NULL COMMENT 'Timestamp when this rate-limit state row was created.',
    updated_at DATETIME NOT NULL COMMENT 'Timestamp when this rate-limit state row was last updated.',
    UNIQUE KEY uk_acst_rl_scope (facility_id, action_type, key_type, key_hash),
    KEY idx_acst_rl_blocked_until (blocked_until)
) COMMENT='Stores hourly, daily, and backoff state for account-setup rate limiting.';
