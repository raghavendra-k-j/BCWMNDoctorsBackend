package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;

import java.util.List;

public interface MedicalHistoryDataRepository extends
        JpaRepository<MedicalHistoryData, Long>,
        JpaSpecificationExecutor<MedicalHistoryData> {
    List<MedicalHistoryData> findByPatientIdAndVisitIdAndVisitType(Long patientId, Integer visitId, String visitType);

    MedicalHistoryData findByMedicalHistoryDataId(Integer medicalHistoryDataId);
}
