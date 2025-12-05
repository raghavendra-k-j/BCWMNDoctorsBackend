package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.CurrentPregnancyEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorNonWorkingDayRepository extends JpaRepository<DoctorNonWorkingDay, Long> {
    List<DoctorNonWorkingDay> findByDoctorIdAndLeaveDateBetween(Long doctorId, LocalDate start, LocalDate end);

    List<DoctorNonWorkingDay> findByBranchIdAndDoctorId(Long branchId, Long patientId);
}
