package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.CurrentPregnancyEntity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorNonWorkingDayRepository extends JpaRepository<DoctorNonWorkingDay, Long> {
    List<DoctorNonWorkingDay> findByDoctorIdAndLeaveDateBetween(Long doctorId, LocalDate start, LocalDate end);

    List<DoctorNonWorkingDay> findByBranchIdAndDoctorIdAndIsActiveTrue(Long branchId, Long patientId);

    Optional<DoctorNonWorkingDay> findByDoctorIdAndBatchIdAndLeaveDate(Long doctorId, Long batchId,LocalDate leaveDate);


    @Query("SELECT COALESCE(MAX(o.batchId), 0) FROM DoctorNonWorkingDay o WHERE o.doctorId = :doctorId ")
    Long findMaxBatchId(Long doctorId);

    Optional<DoctorNonWorkingDay> findByDoctorIdAndBatchIdAndLeaveId(Long doctorId, Long batchId, Long leaveId);

    List<DoctorNonWorkingDay> findByBranchIdAndDoctorIdAndBatchIdAndIsActiveTrue(Long branchId, Long doctorId, Long batchId);

   /* @Query("""
    SELECT CASE WHEN COUNT(n) > 0 THEN true ELSE false END
    FROM DoctorNonWorkingDay n
    WHERE n.doctorId = :doctorId
      AND n.isActive = true
        AND n.leaveDate BETWEEN :startDate AND :endDate
     """)
    boolean existsOverlappingDoctorNonWorkingDays(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );*/

   /* @Query("""
    SELECT CASE WHEN COUNT(n) > 0 THEN true ELSE false END
    FROM DoctorNonWorkingDay n
    WHERE n.doctorId = :doctorId
      AND n.isActive = true
        AND n.leaveDate = :leaveDate 
     """)
    boolean existsOverlappingDoctorNonWorkingDays(
            @Param("doctorId") Long doctorId,
            @Param("leaveDate") LocalDate leaveDate
    );*/

    @Query("""
    SELECT CASE WHEN COUNT(n) > 0 THEN true ELSE false END
    FROM DoctorNonWorkingDay n
    WHERE n.doctorId = :doctorId
      AND n.isActive = true
      AND n.leaveDate = :leaveDate
""")
    boolean existsOverlappingDoctorNonWorkingDays(
            @Param("doctorId") Long doctorId,
            @Param("leaveDate") LocalDate leaveDate
    );


     List<DoctorNonWorkingDay> findByDoctorIdAndBatchIdAndIsActiveTrue(Long doctorId, Long batchId);


    boolean existsByDoctorIdAndLeaveDateAndIsActiveTrue(Long doctorId, LocalDate date);

    @Query("""
SELECT COUNT(dn) > 0
FROM DoctorNonWorkingDay dn
WHERE dn.doctorId = :doctorId
  AND dn.leaveDate = :date
  AND dn.fromDateTime IS NULL
  AND dn.toDateTime IS NULL
  AND dn.isActive = true
""")
    boolean existsFullDayLeave(Long doctorId, LocalDate date);


    @Query("""
    SELECT  CASE WHEN COUNT(*) > 0 THEN true ELSE false END
    FROM DoctorNonWorkingDay dn
    WHERE dn.doctorId = :doctorId
      AND dn.isActive = true
      AND dn.leaveDate = :leaveDate
       AND ( (dn.fromDateTime is not null AND dn.toDateTime is not null) AND (dn.fromDateTime < :toDateTime or dn.toDateTime > :fromDateTime))
   AND ( :leaveId IS NULL OR :leaveId = 0  OR dn.leaveId <> null OR dn.leaveId = leaveId )
""")
    boolean existsOverlappingDoctorHoliday(
            @Param("doctorId") Long doctorId,
            @Param("leaveDate") LocalDate leaveDate,
            @Param("leaveId") Long leaveId,
            @Param("fromDateTime") LocalTime fromDateTime,
            @Param("toDateTime") LocalTime toDateTime);
}
