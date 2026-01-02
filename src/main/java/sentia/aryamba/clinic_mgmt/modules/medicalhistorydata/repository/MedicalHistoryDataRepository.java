package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;

public interface MedicalHistoryDataRepository extends
        JpaRepository<MedicalHistoryData, Long>,
        JpaSpecificationExecutor<MedicalHistoryData> {
}
