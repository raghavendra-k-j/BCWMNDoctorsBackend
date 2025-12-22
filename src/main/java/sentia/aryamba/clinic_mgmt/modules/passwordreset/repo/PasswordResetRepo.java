package sentia.aryamba.clinic_mgmt.modules.passwordreset.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.entities.PasswordResetEntity;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.PasswordResetStatus;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repository for password reset entity operations.
 */
public interface PasswordResetRepo extends JpaRepository<PasswordResetEntity, Long> {

    /**
     * Finds a password reset by facility ID and reset ID.
     */
    Optional<PasswordResetEntity> findByFacilityIdAndId(Long facilityId, Long id);

    /**
     * Counts reset attempts from a specific IP address after a given time.
     * Used for rate limiting.
     */
    @Query("""
            SELECT COUNT(p) FROM PasswordResetEntity p
            WHERE p.ipAddress = :ip
            AND p.createdAt > :since
            """)
    long countAttemptsByIp(@Param("ip") String ipAddress, @Param("since") LocalDateTime since);

    /**
     * Counts reset attempts for a specific email or phone after a given time.
     * Used for rate limiting.
     */
    @Query("""
            SELECT COUNT(p) FROM PasswordResetEntity p
            WHERE (p.email = :identifier OR p.phone = :identifier)
            AND p.createdAt > :since
            """)
    long countAttemptsByIdentifier(@Param("identifier") String identifier, @Param("since") LocalDateTime since);

    /**
     * Expires all pending password reset requests for a user.
     * Called when a new reset is initiated.
     */
    @Modifying
    @Query("""
            UPDATE PasswordResetEntity p
            SET p.status = :newStatus, p.updatedAt = :now
            WHERE p.facilityId = :facilityId
            AND (p.email = :email OR p.phone = :phone)
            AND p.status = :oldStatus
            """)
    void expirePendingRequests(
            @Param("facilityId") Long facilityId,
            @Param("email") String email,
            @Param("phone") String phone,
            @Param("oldStatus") PasswordResetStatus oldStatus,
            @Param("newStatus") PasswordResetStatus newStatus,
            @Param("now") LocalDateTime now
    );

    /**
     * Expires all pending password reset requests for a specific staff member.
     */
    @Modifying
    @Query("""
            UPDATE PasswordResetEntity p
            SET p.status = :newStatus, p.updatedAt = :now
            WHERE p.facilityId = :facilityId
            AND p.staffId = :staffId
            AND p.status = :oldStatus
            """)
    void expirePendingRequestsForStaff(
            @Param("facilityId") Long facilityId,
            @Param("staffId") Long staffId,
            @Param("oldStatus") PasswordResetStatus oldStatus,
            @Param("newStatus") PasswordResetStatus newStatus,
            @Param("now") LocalDateTime now
    );

    /**
     * Expires all pending password reset requests for a specific patient.
     */
    @Modifying
    @Query("""
            UPDATE PasswordResetEntity p
            SET p.status = :newStatus, p.updatedAt = :now
            WHERE p.facilityId = :facilityId
            AND p.patientId = :patientId
            AND p.status = :oldStatus
            """)
    void expirePendingRequestsForPatient(
            @Param("facilityId") Long facilityId,
            @Param("patientId") Long patientId,
            @Param("oldStatus") PasswordResetStatus oldStatus,
            @Param("newStatus") PasswordResetStatus newStatus,
            @Param("now") LocalDateTime now
    );
}
