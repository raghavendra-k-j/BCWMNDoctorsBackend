package sentia.aryamba.clinic_mgmt.modules.session.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;

import java.util.Optional;

@Repository
public interface AccountSetupRepo extends JpaRepository<AccountSetupEntity, Long> {
    Optional<AccountSetupEntity> findByFacilityIdAndToken(Long facilityId, String token);
}