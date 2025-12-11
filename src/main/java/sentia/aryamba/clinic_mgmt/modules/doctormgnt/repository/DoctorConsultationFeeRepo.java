package sentia.aryamba.clinic_mgmt.modules.doctormgnt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.entities.DoctorConsultationFeeEntity;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.models.DoctorConsultationFeeInfo;

import java.util.Optional;

@Repository
public interface DoctorConsultationFeeRepo extends JpaRepository<DoctorConsultationFeeEntity, Long> {
    Optional<DoctorConsultationFeeInfo> getDoctorConsultationFeeByDoctorIdAndApptTypeId(Long apptTypeId, Long doctorId);
}
