package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRefundEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for appointment refund records.
 */
@Repository
public interface ApptRefundRepo extends JpaRepository<ApptRefundEntity, Long> {

    /**
     * Find refund by appointment ID.
     */
    Optional<ApptRefundEntity> findByAppointmentId(Long appointmentId);

    /**
     * Find refund by unique ID.
     */
    Optional<ApptRefundEntity> findByRefundUid(String refundUid);

    /**
     * Find all refunds for a facility.
     */
    List<ApptRefundEntity> findByFacilityIdOrderByCreatedAtDesc(Long facilityId);

    /**
     * Find pending refunds that are ready to be processed.
     * Uses PESSIMISTIC_WRITE to prevent concurrent processing of same refund.
     * 
     * A refund is ready for processing if:
     * - Status is PENDING
     * - nextRetryAt is null (first attempt) OR nextRetryAt <= now
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT r FROM ApptRefundEntity r
            WHERE r.status = 'PENDING'
            AND (r.nextRetryAt IS NULL OR r.nextRetryAt <= :now)
            ORDER BY r.createdAt ASC
            """)
    List<ApptRefundEntity> findPendingRefundsForProcessing(@Param("now") LocalDateTime now);

    /**
     * Find processing refunds that might be stale (for monitoring/alerting).
     * If a refund has been PROCESSING for more than the specified duration,
     * it might indicate a webhook was missed.
     */
    @Query("""
            SELECT r FROM ApptRefundEntity r
            WHERE r.status = 'PROCESSING'
            AND r.lastAttemptedAt < :cutoffTime
            ORDER BY r.lastAttemptedAt ASC
            """)
    List<ApptRefundEntity> findStaleProcessingRefunds(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * Count pending refunds for monitoring.
     */
    @Query("SELECT COUNT(r) FROM ApptRefundEntity r WHERE r.status = 'PENDING'")
    long countPendingRefunds();

    /**
     * Count failed refunds for monitoring.
     */
    @Query("SELECT COUNT(r) FROM ApptRefundEntity r WHERE r.status = 'FAILED'")
    long countFailedRefunds();
}
