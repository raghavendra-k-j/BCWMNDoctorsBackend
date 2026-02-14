package sentia.aryamba.clinic_mgmt.modules.usertoken;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for UserToken entity operations.
 */
@Repository
public interface UserTokenRepo extends JpaRepository<UserTokenEntity, Long> {

    /**
     * Find an active token by facility ID and token string.
     */
    Optional<UserTokenEntity> findByFacilityIdAndTokenAndIsActiveTrue(Long facilityId, String token);

    /**
     * Bulk deactivate all active tokens for a staff member.
     */
    @SuppressWarnings("UnusedReturnValue")
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE UserTokenEntity t SET t.isActive = false WHERE t.staffId = :staffId AND t.isActive = true")
    int deactivateAllTokensForStaff(@Param("staffId") Long staffId);

    /**
     * Bulk deactivate all active tokens for a patient.
     */
    @SuppressWarnings("UnusedReturnValue")
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE UserTokenEntity t SET t.isActive = false WHERE t.patientId = :patientId AND t.isActive = true")
    int deactivateAllTokensForPatient(@Param("patientId") String patientId);

    /**
     * Find the latest active token for a patient by patient ID.
     */
    Optional<UserTokenEntity> findFirstByPatientIdAndIsActiveTrueOrderByCreatedAtDesc(String patientId);
}
