package sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;

import java.time.LocalDate;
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

    @Query("""
SELECT a
FROM DoctorAvailability a
WHERE a.doctorId = :doctorId
  AND a.isActive = true
  AND :startDate <= a.effectiveTo
  AND :endDate >= a.effectiveFrom
  AND :startTime < a.endTime
  AND :endTime > a.startTime
  AND (a.availabilityId IS NULL OR a.availabilityId = 0 OR a.availabilityId != :availabilityId)
""")
    List<DoctorAvailability> findOverlappingAvailabilities(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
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

//    List<DoctorAvailability> findByAvailabilityIdGreaterThanAndDoctorIdAndIsActiveTrue(Long maxAvailabilityId, Long doctorId);
}