package sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface DoctorAvailabilityRepository extends
        JpaRepository<DoctorAvailability, Long>,
        JpaSpecificationExecutor<DoctorAvailability> {
    List<DoctorAvailability> findByDoctorId(Long patientId);

    DoctorAvailability findByDoctorIdAndAvailabilityId(Long patientId, Integer availabilityId);
    // JpaSpecificationExecutor allows dynamic filtering (used in search method)

    @Query("""
    SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END
    FROM DoctorAvailability a
    WHERE a.doctorId = :doctorId
      AND a.isActive = true
       AND :startDate <= a.effectiveTo
      AND :endDate >= a.effectiveFrom
     """)
    boolean existsOverlappingDoctorAvailability(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            List<DoctorAvailability.DayOfWeek> dayOfWeek);

  /*  @Query("""
SELECT a
FROM DoctorAvailability a
WHERE a.doctorId = :doctorId
  AND a.isActive = true
  AND :startDate <= a.effectiveTo
  AND :endDate >= a.effectiveFrom
  AND :startTime < a.endTime
  AND :endTime > a.startTime
 AND (a.availabilityId IS NULL OR a.availabilityId = 0 OR a.availabilityId != :availabilityId)
""")*/
   /* @Query(value = """
    SELECT *
    FROM doctor_availability a
    WHERE a.doctor_id = :doctorId
    AND a.is_active = 1
    AND ( ( :startDateTime between   CONCAT(a.davl_effective_from, ' ', a.davl_start_time)
    and CONCAT(a.davl_effective_to , ' ', a.davl_end_time) )
    OR ( :endDateTime between CONCAT(a.davl_effective_from, ' ', a.davl_start_time)
    and CONCAT(a.davl_effective_to , ' ', a.davl_end_time) ))
    AND  ( :availabilityId IS NULL OR a.doctor_availability_id <> null)
   """ , nativeQuery = true)*/
  @Query(value = """
    SELECT *
    FROM doctor_availability a
    WHERE a.doctor_id = :doctorId
    AND a.is_active = 1
    AND (
            CONCAT(a.davl_effective_from, ' ', a.davl_start_time) < :endDateTime
                   AND CONCAT(a.davl_effective_to, ' ', a.davl_end_time) > :startDateTime
               )
    AND  ( :availabilityId IS NULL OR a.doctor_availability_id <> null)
   """ , nativeQuery = true)
    List<DoctorAvailability> findOverlappingAvailabilities(
            @Param("doctorId") Long doctorId,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime,
//            @Param("startTime") LocalTime startTime,
//            @Param("endTime") LocalTime endTime,
            @Param("availabilityId") Long availabilityId);


    @Query("""
    SELECT distinct doctorId
    FROM DoctorAvailability a Where a.isActive = true
     """)
    List<Long> findDistinctActiveDoctors();

    List<DoctorAvailability> findByDoctorIdAndIsActiveTrue(Long doctorId);


    List<DoctorAvailability> findByAvailabilityIdGreaterThanAndDoctorId(Long availabilityId, Long doctorId);

    List<DoctorAvailability> findByAvailabilityIdGreaterThanAndDoctorIdAndIsActiveTrue(Long availabilityId, Long doctorId);

    DoctorAvailability findByDoctorIdAndAvailabilityIdAndIsActiveTrue(Long doctorId, Long availabilityId);

    @Query("""
    SELECT da
    FROM DoctorAvailability da
    WHERE da.isActive = true
    AND (
        NOT EXISTS (
            SELECT 1
            FROM TimeslotsMetadataEntity tm
            WHERE tm.lastGeneratedAvailabilityId = da.availabilityId
              AND tm.isActive = true
        )
        OR EXISTS (
            SELECT 1
            FROM TimeslotsMetadataEntity tm
            WHERE tm.lastGeneratedAvailabilityId = da.availabilityId
              AND tm.isActive = true
              AND da.effectiveTo <> tm.endDate 
        )
    )
""")
    List<DoctorAvailability> findAvailabilityForSlotGeneration();

//    List<DoctorAvailability> findByAvailabilityIdGreaterThanAndDoctorIdAndIsActiveTrue(Long maxAvailabilityId, Long doctorId);
}