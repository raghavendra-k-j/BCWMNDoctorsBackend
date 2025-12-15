package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.AppointmentDetailsForVisit;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApptRepo extends JpaRepository<ApptEntity, Long>, QueryApptsRepo {

    Optional<ApptEntity> findByFacilityIdAndApptId(Long facilityId, Long apptId);

    @Query(value = "SELECT COALESCE(MAX(appointment_id),0) FROM appointment WHERE patient_id = :patientId FOR UPDATE", nativeQuery = true)
    int lockAndGetMaxApptId(@Param("patientId") Long patientId);

    @Query("""
                SELECT new sentia.aryamba.clinic_mgmt.modules.patientvisit.models.AppointmentDetailsForVisit(
                a.apptId,
                a.patientId,
                a.apptDate as aptDate,
                a.status,
                t.slotStart,
                atm.name,
                COALESCE(p.totalAmount),
                COALESCE(p.status, sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus.INITIATED)
            )
                FROM ApptEntity a
                LEFT JOIN ApptPaymentEntity p
                ON p.apptId = a.apptId
                LEFT JOIN DoctorTimeslot t
                ON t.slotId = a.slotId
                LEFT JOIN AppointmentTypeMasterEntity atm
                ON atm.id = a.apptTypeId
                WHERE a.patientId = :patientId
                ORDER BY a.apptDate DESC
            """)
    List<AppointmentDetailsForVisit> findLatestAppointmentWithPayment(Long patientId);


    //#region Overlapping Appointments with Pessimistic Lock

    /**
     * Finds overlapping appointments with PESSIMISTIC_WRITE lock to prevent race conditions.
     * Checks TENTATIVE, CONFIRMED, and COMPLETED status appointments (excludes CANCELLED).
     * Excludes adjacent times (9:00-9:30 + 9:30-10:00 allowed) but catches actual overlaps.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM ApptEntity a
            WHERE a.patientId = :patientId
            AND a.status IN :statuses
            AND a.startsAt < :endsAt
            AND a.endsAt > :startsAt
            ORDER BY a.startsAt
            """)
    List<ApptEntity> findOverlappingAppointmentsWithLock(
            @Param("patientId") Long patientId,
            @Param("startsAt") LocalDateTime startsAt,
            @Param("endsAt") LocalDateTime endsAt,
            @Param("statuses") List<String> statuses
    );

    /**
     * Same as {@link #findOverlappingAppointmentsWithLock(Long, LocalDateTime, LocalDateTime, List)}
     * But excludes a specific appointment ID (for rescheduling scenarios).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM ApptEntity a
            WHERE a.patientId = :patientId
            AND a.status IN :statuses
            AND a.startsAt < :endsAt
            AND a.endsAt > :startsAt
            AND a.apptId != :excludeApptId
            ORDER BY a.startsAt
            """)
    List<ApptEntity> findOverlappingAppointmentsWithLockExcluding(
            @Param("patientId") Long patientId,
            @Param("startsAt") LocalDateTime startsAt,
            @Param("endsAt") LocalDateTime endsAt,
            @Param("statuses") List<String> statuses,
            @Param("excludeApptId") Long excludeApptId
    );
    //#endregion


    //#region Expired Tentative Appointments (for scheduler)

    /**
     * Finds TENTATIVE appointments whose hold has expired.
     * Uses holdExpiresAt which is pre-calculated at booking time based on facility config.
     * Uses PESSIMISTIC_WRITE lock to prevent race conditions with payment webhooks.
     * <p>
     * This is more efficient than the old approach because:
     * 1. No need to fetch facility config at runtime
     * 2. Single simple comparison: holdExpiresAt < NOW
     * 3. Supports per-facility timeout without multiple queries
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM ApptEntity a
            WHERE a.status = 'TENTATIVE'
            AND a.paymentStatus = 'INITIATED'
            AND a.holdExpiresAt IS NOT NULL
            AND a.holdExpiresAt < :currentTime
            ORDER BY a.holdExpiresAt ASC
            """)
    List<ApptEntity> findExpiredTentativeAppointmentsWithLock(@Param("currentTime") LocalDateTime currentTime);

    /**
     * @deprecated Use {@link #findExpiredTentativeAppointmentsWithLock(LocalDateTime)} instead.
     * This method used createdAt-based calculation which required per-facility config lookup at runtime.
     */
    @Deprecated
    @Query("""
            SELECT a FROM ApptEntity a
            WHERE a.status = 'TENTATIVE'
            AND a.paymentStatus = 'INITIATED'
            AND a.createdAt < :cutoffTime
            ORDER BY a.createdAt ASC
            """)
    List<ApptEntity> findExpiredTentativeAppointments(@Param("cutoffTime") LocalDateTime cutoffTime);
    //#endregion

}
