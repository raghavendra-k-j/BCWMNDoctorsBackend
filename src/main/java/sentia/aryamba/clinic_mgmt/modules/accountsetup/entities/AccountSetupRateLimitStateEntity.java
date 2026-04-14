package sentia.aryamba.clinic_mgmt.modules.accountsetup.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.constants.AccountSetupRateLimitStateConst;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitAction;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitKeyType;

import java.time.LocalDateTime;

/**
 * Persists the current rate-limit window counters and active block state for one
 * facility, action, and hashed request fingerprint scope.
 */
@Entity
@Table(name = AccountSetupRateLimitStateConst.TBL_ACCOUNT_SETUP_RATE_LIMIT_STATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountSetupRateLimitStateEntity {

    /** Primary key for the persisted limiter row. */
    @Id
    @Column(name = AccountSetupRateLimitStateConst.COL_ACCOUNT_SETUP_RATE_LIMIT_STATE_ID, length = EntityConst.UID_LEN)
    private String accountSetupRateLimitStateId;

    /** Facility that owns this limiter state. */
    @Column(name = AccountSetupRateLimitStateConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    /** Protected account-setup action tracked by this limiter row. */
    @Enumerated(EnumType.STRING)
    @Column(name = AccountSetupRateLimitStateConst.COL_ACTION_TYPE, nullable = false, length = 64)
    private AccountSetupRateLimitAction actionType;

    /** Scope of the limiter key, such as raw IP or IP-plus-user-agent fingerprint. */
    @Enumerated(EnumType.STRING)
    @Column(name = AccountSetupRateLimitStateConst.COL_KEY_TYPE, nullable = false, length = 32)
    private AccountSetupRateLimitKeyType keyType;

    /** SHA-256 hash of the normalized limiter key so raw request metadata is never stored. */
    @Column(name = AccountSetupRateLimitStateConst.COL_KEY_HASH, nullable = false, length = 64)
    private String keyHash;

    /** Start timestamp of the current fixed one-hour counting window. */
    @Column(name = AccountSetupRateLimitStateConst.COL_HOUR_WINDOW_STARTED_AT, nullable = false)
    private LocalDateTime hourWindowStartedAt;

    /** Number of allowed requests consumed in the current hour window. */
    @Column(name = AccountSetupRateLimitStateConst.COL_HOUR_COUNT, nullable = false)
    private Integer hourCount;

    /** Start timestamp of the current fixed one-day counting window. */
    @Column(name = AccountSetupRateLimitStateConst.COL_DAY_WINDOW_STARTED_AT, nullable = false)
    private LocalDateTime dayWindowStartedAt;

    /** Number of allowed requests consumed in the current day window. */
    @Column(name = AccountSetupRateLimitStateConst.COL_DAY_COUNT, nullable = false)
    private Integer dayCount;

    /** Escalation level used to calculate the next backoff duration after a new breach. */
    @Column(name = AccountSetupRateLimitStateConst.COL_BLOCK_LEVEL, nullable = false)
    private Integer blockLevel;

    /** End of the currently active block, or null when requests are allowed. */
    @Column(name = AccountSetupRateLimitStateConst.COL_BLOCKED_UNTIL)
    private LocalDateTime blockedUntil;

    /** Standard creation timestamp for auditing and debugging limiter rows. */
    @Column(name = EntityConst.COL_CREATED_AT, nullable = false)
    private LocalDateTime createdAt;

    /** Standard update timestamp for auditing and debugging limiter rows. */
    @Column(name = EntityConst.COL_UPDATED_AT, nullable = false)
    private LocalDateTime updatedAt;

    /** Initializes audit timestamps when the limiter row is first inserted. */
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    /** Refreshes the update timestamp whenever limiter state changes. */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
