package sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface FacilityHolidayRepository extends JpaRepository<FacilityHoliday, Long>
        , JpaSpecificationExecutor<FacilityHoliday> {
    List<FacilityHoliday> findByFacilityIdAndHolidayDateBetweenAndIsActiveTrue(Long facilityId, LocalDate start, LocalDate end);

    List<FacilityHoliday> findByFacilityIdAndIsActiveTrue(Long facilityId);

    @Query("SELECT COALESCE(MAX(o.transId), 0) FROM FacilityHoliday o WHERE o.facilityId = :facilityId ")
    Long findMaxTransId(Long facilityId);

    FacilityHoliday findByHolidayId(Long patientId);

    FacilityHoliday findByFacilityIdAndTransIdAndHolidayDateAndIsActiveTrue(Long facilityId, Long transId, LocalDate holidayDate);

    List<FacilityHoliday> findByFacilityIdAndTransIdAndIsActiveTrue(Long facilityId, Long holidayId);

    /*@Query("""
    SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END
    FROM FacilityHoliday h
    WHERE h.facilityId = :facilityId
      AND h.isActive = true
            AND h.holidayDate BETWEEN :startDate AND :endDate
     """)
    boolean existsOverlappingHoliday(
            @Param("facilityId") Long facilityId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );*/


   /* @Query("""
    SELECT h
    FROM FacilityHoliday h
    WHERE h.facilityId = :facilityId
      AND h.isActive = true
      AND h.holidayDate = :holidayDate
       AND ( (h.fromTime != null AND h.toTime != null) AND :fromTime BETWEEN h.fromTime AND h.toTime
       OR :toTime BETWEEN h.fromTime AND h.toTime)
   AND ( :transId IS NULL OR :transId = 0  OR h.transId <> null )
""")*/
   @Query("""
    SELECT  CASE WHEN COUNT(*) > 0 THEN true ELSE false END
    FROM FacilityHoliday h
    WHERE h.facilityId = :facilityId
      AND h.isActive = true
      AND h.holidayDate = :holidayDate
       AND ( (h.fromTime is not null AND h.toTime is not null) AND (h.fromTime < :toTime or h.toTime > :fromTime))
   AND ( :holidayId IS NULL OR :holidayId = 0  OR h.holidayId <> null or h.holidayId = :holidayId) 
""")
    boolean existsOverlappingHoliday(
            @Param("facilityId") Long facilityId,
            @Param("holidayDate") LocalDate leaveDate,
            @Param("holidayId") Long holidayId,
            @Param("fromTime") LocalTime fromTime,
            @Param("toTime") LocalTime toTime);

    boolean existsByFacilityIdAndHolidayDateAndIsActiveTrue(Long facilityId, LocalDate date);

}