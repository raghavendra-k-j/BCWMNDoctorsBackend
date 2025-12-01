package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface DoctorNonWorkingDayRepository extends JpaRepository<DoctorNonWorkingDay, Long> {
    List<DoctorNonWorkingDay> findByDoctorIdAndLeaveDateBetween(Long doctorId, LocalDate start, LocalDate end);
}
