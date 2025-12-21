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

    /**
     * Finds a verification entity by facility ID and verification ID.
     *
     * @param facilityId     the facility ID
     * @param verificationId the verification ID
     * @return the verification entity, or empty if not found
     */
    @Query("SELECT v FROM VerificationEntity v WHERE v.facilityId = :facilityId AND v.verificationId = :verificationId")
    Optional<VerificationEntity> findByFacilityIdAndVerificationId(
            @Param("facilityId") Long facilityId,
            @Param("verificationId") Long verificationId);

    /**
     * Counts verification attempts from a specific IP address after a given time.
     * Used for rate limiting to prevent brute force attacks.
     *
     * @param ipAddress client IP address
     * @param since     start time for counting (e.g., last 15 minutes)
     * @return number of attempts from this IP since the specified time
     */
    @Query("""
            SELECT COUNT(v) FROM VerificationEntity v
            WHERE v.ipAddress = :ip
            AND v.createdAt > :since
            """)
    long countAttemptsByIp(@Param("ip") String ipAddress, @Param("since") LocalDateTime since);

    /**
     * Counts verification attempts for a specific email or phone after a given time.
     * Used for rate limiting to prevent OTP spam for a single user.
     *
     * @param identifier email or phone number
     * @param since      start time for counting (e.g., last 15 minutes)
     * @return number of attempts for this identifier since the specified time
     */
    @Query("""
            SELECT COUNT(v) FROM VerificationEntity v
            WHERE (v.email = :identifier OR v.phone = :identifier)
            AND v.createdAt > :since
            """)
    long countAttemptsByEmailOrPhone(@Param("identifier") String identifier, @Param("since") LocalDateTime since);

    /**
     * Updates status for all pending email verifications with the given intent.
     * Used to invalidate previous OTPs when a new one is requested.
     */
    @Modifying
    @Query("""
            UPDATE VerificationEntity v 
            SET v.status = :newStatus 
            WHERE v.email = :email 
            AND v.verificationIntent = :intent 
            AND v.status = :oldStatus
            """)
    void updateStatusForPendingVerificationsByEmail(
            @Param("email") String email,
            @Param("intent") VerificationIntent intent,
            @Param("oldStatus") VerificationStatus oldStatus,
            @Param("newStatus") VerificationStatus newStatus);

    /**
     * Updates status for all pending phone verifications with the given intent.
     * Used to invalidate previous OTPs when a new one is requested.
     */
    @Modifying
    @Query("""
            UPDATE VerificationEntity v 
            SET v.status = :newStatus 
            WHERE v.phone = :phone 
            AND v.verificationIntent = :intent 
            AND v.status = :oldStatus
            """)
    void updateStatusForPendingVerificationsByPhone(
            @Param("phone") String phone,
            @Param("intent") VerificationIntent intent,
            @Param("oldStatus") VerificationStatus oldStatus,
            @Param("newStatus") VerificationStatus newStatus);
}
