package sentia.aryamba.clinic_mgmt.modules.accountsetup.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.entities.AccountSetupEntity;

/**
 * Repository for Account Setup entity
 */
@Repository
public interface AccountSetupRepo extends JpaRepository<AccountSetupEntity, String> {
    // No methods for now
}
