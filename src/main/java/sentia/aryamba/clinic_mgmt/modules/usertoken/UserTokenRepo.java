package sentia.aryamba.clinic_mgmt.modules.usertoken;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for UserToken entity operations.
 * Code Review: COMPLETED
 */
@Repository
public interface UserTokenRepo extends JpaRepository<UserTokenEntity, Long> {

    /**
     * Find an active token by facility ID and token string.
     */
    Optional<UserTokenEntity> findByFacilityIdAndTokenAndIsActiveTrue(Long facilityId, String token);
}