package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import jakarta.persistence.LockModeType;
import jakarta.validation.constraints.NotNull;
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
                            a.reason,
                            t.slotStart,
                            atm.name,
                            COALESCE(p.totalAmount),
                            COALESCE(p.status, sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus.PENDING)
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

        // #region Overlapping Appointments with Pessimistic Lock

        /**
         * Finds overlapping appointments with PESSIMISTIC_WRITE lock to prevent race
         * conditions.
         * Checks TENTATIVE, CONFIRMED, and COMPLETED status appointments (excludes
         * CANCELLED).
         * Excludes adjacent times (9:00-9:30 + 9:30-10:00 allowed) but catches actual
         * overlaps.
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
                        @Param("statuses") List<String> statuses);

        /**
         * Same as
         * {@link #findOverlappingAppointmentsWithLock(Long, LocalDateTime, LocalDateTime, List)}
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
                        @Param("excludeApptId") Long excludeApptId);
        // #endregion

        // #region Expired Tentative Appointments (for scheduler)

        /**
         * Finds IDs of TENTATIVE appointments whose hold has expired.
         * Returns only IDs without lock - individual processing will acquire locks.
         * More efficient for batch processing as it doesn't lock all rows at once.
         */
        @Query("""
                        SELECT a.apptId FROM ApptEntity a
                        WHERE a.status = 'TENTATIVE'
                        AND a.holdExpiresAt IS NOT NULL
                        AND a.holdExpiresAt < :currentTime
                        ORDER BY a.holdExpiresAt ASC
                        """)
        List<Long> findExpiredTentativeAppointmentIds(@Param("currentTime") LocalDateTime currentTime);

        /**
         * Fetches a single appointment by ID with PESSIMISTIC_WRITE lock.
         * Used for per-appointment processing to prevent race conditions.
         */
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("SELECT a FROM ApptEntity a WHERE a.apptId = :apptId")
        Optional<ApptEntity> findByIdWithLock(@Param("apptId") Long apptId);

        /**
         * Acquires an EXCLUSIVE WRITE LOCK (SELECT ... FOR UPDATE) on the appointment
         * Code Review: COMPLETED
         */
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("SELECT a FROM ApptEntity a WHERE a.apptId = :apptId")
        Optional<ApptEntity> findByIdForExclusiveWrite(@Param("apptId") Long apptId);

}
