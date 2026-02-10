package sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FacilityHolidayRepository extends JpaRepository<FacilityHoliday, Long>
        , JpaSpecificationExecutor<FacilityHoliday> {
    List<FacilityHoliday> findByFacilityIdAndHolidayDateBetweenAndIsActive(Long facilityId, LocalDate start, LocalDate end,boolean active);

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


    @Query("""
    SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END
    FROM FacilityHoliday h
    WHERE h.facilityId = :facilityId
      AND h.isActive = true
      AND h.holidayDate = :holidayDate
      AND h.transId != :transId
""")
    boolean existsOverlappingHoliday(
            @Param("facilityId") Long facilityId,
            @Param("holidayDate") LocalDate leaveDate,
            @Param("transId") Long transId

            );

    boolean existsByFacilityIdAndHolidayDateAndIsActiveTrue(Long facilityId, LocalDate date);

}