package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorFeeEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorFeeRepo extends JpaRepository<DoctorFeeEntity, Long> {
    Optional<DoctorFeeEntity> findByFeeId(Long feeId);
    List<DoctorFeeEntity> findAllByDoctorId(Long doctorId);
    List<DoctorFeeEntity> findAllByDoctorIdAndIsActiveTrue(Long doctorId);
    Optional<DoctorFeeEntity> findByDoctorIdAndIsDefaultTrueAndIsActiveTrue(Long doctorId);
    Optional<DoctorFeeEntity> findByDoctorIdAndIsCustomTrueAndIsActiveTrue(Long doctorId);
    Optional<DoctorFeeEntity> findByFeeIdAndDoctorIdAndIsActiveTrue(Long feeId, Long doctorId);
}
