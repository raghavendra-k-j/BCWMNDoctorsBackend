package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.CurrentPregnancyEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorNonWorkingDayRepository extends JpaRepository<DoctorNonWorkingDay, Long> {
    List<DoctorNonWorkingDay> findByDoctorIdAndLeaveDateBetween(Long doctorId, LocalDate start, LocalDate end);

    List<DoctorNonWorkingDay> findByBranchIdAndDoctorIdAndIsActiveTrue(Long branchId, Long patientId);

    Optional<List<DoctorNonWorkingDay>> findByDoctorIdAndBatchId(Long doctorId, Long batchId);


    @Query("SELECT COALESCE(MAX(o.batchId), 0) FROM DoctorNonWorkingDay o WHERE o.doctorId = :doctorId ")
    Long findMaxBatchId(Long doctorId);

    Optional<DoctorNonWorkingDay> findByDoctorIdAndBatchIdAndLeaveId(Long doctorId, Long batchId, Long leaveId);
}
