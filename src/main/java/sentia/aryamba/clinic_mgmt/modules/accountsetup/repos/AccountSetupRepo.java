package sentia.aryamba.clinic_mgmt.modules.accountsetup.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.entities.AccountSetupEntity;

import java.time.LocalDateTime;

/**
 * Repository for persisted account-setup flows.
 */
@Repository
public interface AccountSetupRepo extends JpaRepository<AccountSetupEntity, String> {

    /**
     * Deletes account-setup rows that have already expired.
     *
     * @param cutoffTime rows with {@code expiresAt} before this value will be removed
     * @return number of rows deleted by the cleanup run
     */
    @Modifying
    @Query("DELETE FROM AccountSetupEntity a WHERE a.expiresAt < :cutoffTime")
    long deleteByExpiresAtBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
}
