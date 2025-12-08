package sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface FacilityHolidayRepository extends JpaRepository<FacilityHoliday, Long> {
    List<FacilityHoliday> findByFacilityIdAndHolidayDateBetweenAndIsActive(Long facilityId, LocalDate start, LocalDate end,boolean active);

    List<FacilityHoliday> findByFacilityIdAndIsActiveTrue(Long facilityId);

    @Query("SELECT COALESCE(MAX(o.transId), 0) FROM FacilityHoliday o WHERE o.facilityId = :facilityId and o.branchId = :branchId ")
    Long findMaxTransId(Long facilityId,Long branchId);

    FacilityHoliday findByHolidayId(Long patientId);

    List<FacilityHoliday> findByFacilityIdAndBranchIdAndTransId(Long facilityId, Long branchId, Long transId);
}