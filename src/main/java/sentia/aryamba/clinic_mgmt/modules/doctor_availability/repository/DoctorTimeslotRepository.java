package sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorTimeslot;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DoctorTimeslotRepository extends JpaRepository<DoctorTimeslot, Long> {

    List<DoctorTimeslot> findByDoctorId(Long doctorId);

    List<DoctorTimeslot> findByDoctorIdAndSlotDateBetween(Long doctorId, LocalDate start, LocalDate end);

    void deleteByDoctorIdAndSlotDateBetween(Long doctorId, LocalDate start, LocalDate end);

   /* List<DoctorTimeslot> findByDoctorIdAndIsActiveAndSlotDateAndSlotStartBetweenAndSlotEndBetween(
            Long doctorId,
            boolean isActive,
            LocalDate slotDate,
            LocalDateTime startFrom,
            LocalDateTime startTo,
            LocalDateTime endFrom,
            LocalDateTime endTo
    );*/

    @Query("""
SELECT d
FROM DoctorTimeslot d
WHERE d.doctorId = :doctorId
  AND d.isActive = :isActive
  AND d.slotDate = :slotDate
  AND (
        ( :startFrom IS NULL AND :startTo IS NULL )
        OR
        (
         ( d.slotStart BETWEEN :startFrom AND :startTo)
          OR  ( d.slotEnd   BETWEEN :endFrom   AND :endTo )
        )
      )
""")
    List<DoctorTimeslot> findDoctorTimeslots(
            @Param("doctorId") Long doctorId,
            @Param("isActive") boolean isActive,
            @Param("slotDate") LocalDate slotDate,
            @Param("startFrom") LocalDateTime startFrom,
            @Param("startTo") LocalDateTime startTo,
            @Param("endFrom") LocalDateTime endFrom,
            @Param("endTo") LocalDateTime endTo
    );

    List<DoctorTimeslot> findBySlotDateAndIsActiveTrue(LocalDate date);

    List<DoctorTimeslot> findBySlotDateAndIsActiveFalse(LocalDate date);


        boolean existsByDoctorIdAndSlotStartBetweenAndIsBookedTrueAndIsActiveTrue(
                Long doctorId,
                LocalDateTime start,
                LocalDateTime end
        );

    boolean existsByDoctorIdAndStatusInAndIsActiveTrueAndSlotStartBetweenAndSlotStartGreaterThanEqual(
            Long doctorId,
            String[] status,
            LocalDateTime start,
            LocalDateTime end,
            LocalDateTime today
    );

    boolean existsByFacilityIdAndStatusInAndIsActiveTrueAndSlotStartBetween(
            Long facilityId,
            String[] status,
            LocalDateTime start,
            LocalDateTime end
    );



    List<DoctorTimeslot> findByDoctorAvailabilityAvailabilityId(Long availabilityId);

    @Transactional
    @Modifying
    @Query("DELETE FROM DoctorTimeslot d WHERE d.doctorAvailability.availabilityId = :availabilityId")
    void deleteByAvailabilityId(@Param("availabilityId") Long availabilityId);

    DoctorTimeslot findByslotId(Long slotId);


    @Query("""
SELECT d
FROM DoctorTimeslot d
WHERE d.facilityId = :facilityId
  AND d.isActive = :isActive
  AND d.slotDate = :slotDate
  AND (
        ( :startFrom IS NULL AND :startTo IS NULL )
        OR
        (
         ( d.slotStart BETWEEN :startFrom AND :startTo)
          OR  ( d.slotEnd   BETWEEN :endFrom   AND :endTo )
        )
      )
""")
    List<DoctorTimeslot> findDoctorTimeslotsAtFacilityLevel(
            @Param("facilityId") Long facilityId,
            @Param("isActive") boolean isActive,
            @Param("slotDate") LocalDate slotDate,
            @Param("startFrom") LocalDateTime startFrom,
            @Param("startTo") LocalDateTime startTo,
            @Param("endFrom") LocalDateTime endFrom,
            @Param("endTo") LocalDateTime endTo
    );

    /*List<DoctorTimeslot> findByDoctorIdAndDoctorAvailability_AvailabilityIdAndStatusInAndIsActiveTrue(
            Long doctorId,
            Long availabilityId,
            String[] status
    );*/

    List<DoctorTimeslot> findByDoctorIdAndStatusInAndIsActiveTrueAndSlotStartBetweenAndSlotStartGreaterThanEqual(
            Long doctorId,
            String[] status,
            LocalDateTime start,
            LocalDateTime end,
            LocalDateTime today
    );

    List<DoctorTimeslot>  findByFacilityIdAndStatusInAndIsActiveTrueAndSlotStartBetweenAndSlotStartGreaterThanEqual(
            Long facilityId,
            String[] status,
            LocalDateTime start,
            LocalDateTime end, LocalDateTime today
    );

}