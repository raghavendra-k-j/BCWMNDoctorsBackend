package sentia.aryamba.clinic_mgmt.modules.doctormgnt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.entities.DoctorConsultationFeeEntity;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.models.DoctorConsultationFeeInfo;

import java.util.Optional;

@Repository
public interface DoctorConsultationFeeRepo extends JpaRepository<DoctorConsultationFeeEntity, Long> {


    @Query("SELECT new sentia.aryamba.clinic_mgmt.modules.doctormgnt.models.DoctorConsultationFeeInfo(" +
            "d.doctorConsultationFeeId, " +
            "d.doctorId, " +
            "d.apptTypeId, " +
            "d.feeAmount, " +
            "d.minAmount, " +
            "d.maxAmount) " +
            "FROM DoctorConsultationFeeEntity d " +
            "WHERE d.doctorId = :doctorId AND d.apptTypeId = :apptTypeId AND d.isActive = true")
    DoctorConsultationFeeInfo getDoctorConsultationFeeByDoctorIdAndApptTypeId(
            @Param("doctorId") Long doctorId,
            @Param("apptTypeId") Long apptTypeId
    );


}
