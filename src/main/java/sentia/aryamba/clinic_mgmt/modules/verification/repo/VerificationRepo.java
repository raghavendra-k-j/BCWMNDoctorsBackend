package sentia.aryamba.clinic_mgmt.modules.verification.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationIntent;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationStatus;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repository for verification entity operations.
 */
public interface VerificationRepo extends JpaRepository<VerificationEntity, Long> {

    Optional<VerificationEntity> findByVerificationId(Long verificationId);


    /**
     * Counts verification attempts from a specific IP address after a given time.
     * Used for rate limiting.
     */
    @Query("""
            SELECT COUNT(v) FROM VerificationEntity v
            WHERE v.ipAddress = :ip
            AND v.createdAt > :since
            """)
    long countAttemptsByIp(@Param("ip") String ipAddress, @Param("since") LocalDateTime since);

    /**
     * Counts verification attempts for a specific email or phone after a given time.
     * Used for rate limiting.
     */
    @Query("""
            SELECT COUNT(v) FROM VerificationEntity v
            WHERE (v.email = :identifier OR v.phone = :identifier)
            AND v.createdAt > :since
            """)
    long countAttemptsByIdentifier(@Param("identifier") String identifier, @Param("since") LocalDateTime since);

    /**
     * Expires all pending verification requests for a specific staff member and intent.
     */
    @Modifying
    @Query("""
            UPDATE VerificationEntity v
            SET v.status = :newStatus, v.updatedAt = :now
            WHERE v.facilityId = :facilityId
            AND v.staffId = :staffId
            AND v.intent = :intent
            AND v.status = :oldStatus
            """)
    void expirePendingRequestsForStaff(@Param("facilityId") Long facilityId,
                                       @Param("staffId") Long staffId,
                                       @Param("intent") VerificationIntent intent,
                                       @Param("oldStatus") VerificationStatus oldStatus,
                                       @Param("newStatus") VerificationStatus newStatus,
                                       @Param("now") LocalDateTime now);

    /**
     * Expires all pending verification requests for a specific patient and intent.
     */
    @Modifying
    @Query("""
            UPDATE VerificationEntity v
            SET v.status = :newStatus, v.updatedAt = :now
            WHERE v.facilityId = :facilityId
            AND v.patientId = :patientId
            AND v.intent = :intent
            AND v.status = :oldStatus
            """)
    void expirePendingRequestsForPatient(@Param("facilityId") Long facilityId,
                                         @Param("patientId") Long patientId,
                                         @Param("intent") VerificationIntent intent,
                                         @Param("oldStatus") VerificationStatus oldStatus,
                                         @Param("newStatus") VerificationStatus newStatus,
                                         @Param("now") LocalDateTime now);


    Optional<VerificationEntity> findByActionId(String actionId);
}
