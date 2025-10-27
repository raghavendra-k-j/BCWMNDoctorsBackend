package sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface FacilityHolidayRepository extends JpaRepository<FacilityHoliday, Long> {
    List<FacilityHoliday> findByFacilityIdAndHolidayDateBetween(Integer facilityId, LocalDate start, LocalDate end);
}