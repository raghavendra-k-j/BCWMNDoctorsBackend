package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.AppointmentDetailsForVisit;

@Repository
public interface ApptRepo extends JpaRepository<ApptEntity, Long> {

    /**
     * Fetches an appointment by facility ID and appointment ID.
     * Code Review: COMPLETED
     */
    Optional<ApptEntity> findByFacilityIdAndApptId(Long facilityId, Long apptId);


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
    List<AppointmentDetailsForVisit> findLatestAppointmentWithPayment(String patientId);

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
            @Param("patientId") String patientId,
            @Param("startsAt") LocalDateTime startsAt,
            @Param("endsAt") LocalDateTime endsAt,
            @Param("statuses") List<String> statuses);

    /**
     * Same as
     * {@link #findOverlappingAppointmentsWithLock(String, LocalDateTime, LocalDateTime, List)}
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
            @Param("patientId") String patientId,
            @Param("startsAt") LocalDateTime startsAt,
            @Param("endsAt") LocalDateTime endsAt,
            @Param("statuses") List<String> statuses,
            @Param("excludeApptId") Long excludeApptId);
    // #endregion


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
     * Finds IDs of CONFIRMED appointments that should be auto-expired.
     * Returns appointments where end time has passed beyond the expiry buffer.
     */
    @Query("""
            SELECT a.apptId FROM ApptEntity a
            WHERE a.status = 'CONFIRMED'
            AND (a.isExpired IS NULL OR a.isExpired = false)
            AND a.endsAt < :cutoffTime
            ORDER BY a.endsAt ASC
            """)
    List<Long> findExpiredConfirmedAppointmentIds(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * Fetches a single appointment by ID with PESSIMISTIC_WRITE lock.
     * Used for per-appointment processing to prevent race conditions.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM ApptEntity a WHERE a.apptId = :apptId")
    Optional<ApptEntity> findByIdWithLock(@Param("apptId") Long apptId);

    /**
     * Finds which of the given IDs already exist in the database.
     * Used for efficient batch collision checking during ID generation.
     * Code Review: COMPLETED
     */
    @Query("SELECT a.apptId FROM ApptEntity a WHERE a.apptId IN :ids")
    Set<Long> findExistingIdsByIdIn(@Param("ids") List<Long> ids);


    /**
     * Check whether an appointment exists for the given patient ID and appointment ID.
     * Code Review: COMPLETED
     */
    boolean existsByApptIdAndPatientId(Long apptId, String patientId);

    /**
     * Check whether an appointment exists for the given appointment ID and doctor ID.
     * Code Review: COMPLETED
     */
    boolean existsByApptIdAndDoctorId(Long apptId, Long doctorId);


    Optional<ApptEntity> findByApptIdAndPatientId(Long appId, String patientId);

    /**
     * Fetch the currently ongoing confirmed appointments for a doctor based on the current time.
     * Code Review: COMPLETED
     */
    @Query("""
            SELECT a FROM ApptEntity a
            WHERE a.doctorId = :doctorId
            AND a.status = 'CONFIRMED'
            AND a.startsAt <= :currentTime
            AND a.endsAt >= :currentTime
            ORDER BY a.startsAt ASC
            """)
    List<ApptEntity> findOngoingAppointments(
        @Param("doctorId") Long doctorId, 
        @Param("currentTime") LocalDateTime currentTime);

    /**
     * Fetch the currently ongoing confirmed appointments for a patient based on the current time.
     * CODE REVIEW: COMPLETED
     */
    @Query("""
            SELECT a FROM ApptEntity a
            WHERE a.patientId = :patientId
            AND a.status = 'CONFIRMED'
            AND a.startsAt <= :currentTime
            AND a.endsAt >= :currentTime
            ORDER BY a.startsAt ASC
            """)
    List<ApptEntity> findOngoingAppointmentsForPatient(
        @Param("patientId") String patientId,
        @Param("currentTime") LocalDateTime currentTime);

    /**
     * Finds the most recent COMPLETED appointment for a patient.
     * Returns appointments sorted by appointment date and start time descending.
     */
    @Query("""
            SELECT a FROM ApptEntity a
            WHERE a.patientId = :patientId
            AND a.status = 'COMPLETED'
            ORDER BY a.apptDate DESC, a.startsAt DESC
            LIMIT 1
            """)
    Optional<ApptEntity> findLastCompletedAppointmentByPatientId(@Param("patientId") String patientId);

    @Query("""
        SELECT a
        FROM ApptEntity a
        WHERE a.doctorId = :doctorId
        AND a.status = sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus.CONFIRMED
        AND a.startsAt < :endTime
        AND a.endsAt > :startTime
    """)
    List<ApptEntity> findConfirmedAppointmentsBetween(
            Long doctorId,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    @Query("""
            SELECT COUNT(a.apptId) FROM ApptEntity a
            WHERE a.facilityId = :facilityId
            AND a.status = sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus.CONFIRMED
            AND a.isExpired = true
            """)
    long countExpiredAppointmentsByFacilityId(@Param("facilityId") Long facilityId);

    @Query("""
            SELECT COUNT(a.apptId) FROM ApptEntity a
            WHERE a.facilityId = :facilityId
            AND a.patientId = :patientId
            AND a.status = sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus.CONFIRMED
            AND a.isExpired = true
            """)
    long countExpiredAppointmentsByFacilityIdAndPatientId(
            @Param("facilityId") Long facilityId,
            @Param("patientId") String patientId);

    @Query("""
            SELECT COUNT(a.apptId) FROM ApptEntity a
            WHERE a.facilityId = :facilityId
            AND a.doctorId = :doctorId
            AND a.status = sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus.CONFIRMED
            AND a.isExpired = true
            """)
    long countExpiredAppointmentsByFacilityIdAndDoctorId(
            @Param("facilityId") Long facilityId,
            @Param("doctorId") Long doctorId);

    /**
     * Finds appointment IDs that currently have live participants in their meeting.
     * Uses DB-level filtering for efficiency - only returns IDs with active participants.
     * Filters by: ONLINE consultation mode, live participant, IN_CALL presence, recent lastActiveAt.
     */
    @Query("""
            SELECT DISTINCT a.apptId as apptId
            FROM ApptEntity a
            INNER JOIN MeetingParticipantEntity p
            ON p.apptMeetingId = a.meetingId
            WHERE a.facilityId = :facilityId
            AND a.apptId IN :apptIds
            AND a.consultationMode = sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode.ONLINE
            AND a.meetingId IS NOT NULL
            AND p.isLive = true
            AND p.presenceLocation = sentia.aryamba.clinic_mgmt.modules.appointments.models.PresenceLocation.IN_CALL
            AND p.lastActiveAt > :threshold
            """)
    List<LiveParticipantStatusDto> findApptIdsWithLiveParticipants(
            @Param("facilityId") Long facilityId,
            @Param("apptIds") List<Long> apptIds,
            @Param("threshold") LocalDateTime threshold
    );
}
