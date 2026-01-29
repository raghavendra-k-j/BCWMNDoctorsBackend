package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;

import java.util.List;

public interface MedicalHistoryDataRepository extends
        JpaRepository<MedicalHistoryData, Long>,
        JpaSpecificationExecutor<MedicalHistoryData> {
    List<MedicalHistoryData> findByPatientIdAndVisitIdAndVisitType(String patientId, Integer visitId, String visitType);

    MedicalHistoryData findByMedicalHistoryDataId(Integer medicalHistoryDataId);

    @Query("""
    SELECT m
    FROM MedicalHistoryData m
    WHERE m.visitId = :visitId and m.patientId = :patientId   ORDER BY m.medicalHistoryDataId
""")
    List<MedicalHistoryData> findByVisitId(String patientId, @Param("visitId") Integer visitId);

    List<MedicalHistoryData> findByPatientIdAndCategory(String patientId, String category);

}
