package sentia.aryamba.clinic_mgmt.modules.verification.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationIntent;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repository for verification entity operations.
 */
public interface VerificationRepo extends JpaRepository<VerificationEntity, Long> {

    Optional<VerificationEntity> findByActionId(String actionId);

    /**
     * Count verifications by staff ID and intent within a time window.
     * Used for user-based rate limiting.
     */
    @Query("""
        SELECT COUNT(v) FROM VerificationEntity v 
        WHERE v.staffId = :staffId 
        AND v.intent = :intent 
        AND v.createdAt >= :since
        """)
    long countByStaffIdAndIntentSince(
        @Param("staffId") Long staffId,
        @Param("intent") VerificationIntent intent,
        @Param("since") LocalDateTime since
    );

    /**
     * Count verifications by patient ID and intent within a time window.
     * Used for user-based rate limiting.
     */
    @Query("""
        SELECT COUNT(v) FROM VerificationEntity v 
        WHERE v.patientId = :patientId 
        AND v.intent = :intent 
        AND v.createdAt >= :since
        """)
    long countByPatientIdAndIntentSince(
        @Param("patientId") String patientId,
        @Param("intent") VerificationIntent intent,
        @Param("since") LocalDateTime since
    );
}
