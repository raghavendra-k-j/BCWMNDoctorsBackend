package sentia.aryamba.clinic_mgmt.modules.accountsetup.repos;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.entities.AccountSetupRateLimitStateEntity;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitAction;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitKeyType;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repository for locking and creating account-setup rate-limit state rows.
 */
public interface AccountSetupRateLimitRepo extends JpaRepository<AccountSetupRateLimitStateEntity, String> {

    /**
     * Loads an existing state row with a write lock so concurrent requests for the same
     * scope cannot both consume the same quota boundary.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT state
            FROM AccountSetupRateLimitStateEntity state
            WHERE state.facilityId = :facilityId
            AND state.actionType = :actionType
            AND state.keyType = :keyType
            AND state.keyHash = :keyHash
            """)
    Optional<AccountSetupRateLimitStateEntity> findForUpdate(
            @Param("facilityId") Long facilityId,
            @Param("actionType") AccountSetupRateLimitAction actionType,
            @Param("keyType") AccountSetupRateLimitKeyType keyType,
            @Param("keyHash") String keyHash
    );

    /**
     * Creates the missing row if it does not already exist. MySQL `INSERT IGNORE`
     * keeps concurrent first-write races idempotent so the caller can lock the row afterwards.
     */
    @Modifying
    @Query(value = """
            INSERT IGNORE INTO account_setup_rate_limit_state (
                account_setup_rate_limit_state_id,
                facility_id,
                action_type,
                key_type,
                key_hash,
                hour_window_started_at,
                hour_count,
                day_window_started_at,
                day_count,
                block_level,
                blocked_until,
                created_at,
                updated_at
            ) VALUES (
                :stateId,
                :facilityId,
                :actionType,
                :keyType,
                :keyHash,
                :hourWindowStartedAt,
                0,
                :dayWindowStartedAt,
                0,
                0,
                NULL,
                :createdAt,
                :updatedAt
            )
            """, nativeQuery = true)
    int insertIgnore(
            @Param("stateId") String stateId,
            @Param("facilityId") Long facilityId,
            @Param("actionType") String actionType,
            @Param("keyType") String keyType,
            @Param("keyHash") String keyHash,
            @Param("hourWindowStartedAt") LocalDateTime hourWindowStartedAt,
            @Param("dayWindowStartedAt") LocalDateTime dayWindowStartedAt,
            @Param("createdAt") LocalDateTime createdAt,
            @Param("updatedAt") LocalDateTime updatedAt
    );
}
