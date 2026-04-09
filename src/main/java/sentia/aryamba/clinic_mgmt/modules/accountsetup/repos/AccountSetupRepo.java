package sentia.aryamba.clinic_mgmt.modules.accountsetup.repos;

import org.springframework.data.jpa.repository.JpaRepository;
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
    long deleteByExpiresAtBefore(LocalDateTime cutoffTime);
}
