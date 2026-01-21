package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.DiagnosisEntity;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;

import java.util.List;

public interface DiagnosisRepository  extends
        JpaRepository<DiagnosisEntity, Long>,
        JpaSpecificationExecutor<DiagnosisEntity> {

    DiagnosisEntity findByVisitDiagnosisId(Integer visitDiagnosisId);

    List<DiagnosisEntity> findByPatientIdAndVisitIdAndVisitType(String patientId, Integer visitId, String visitType);


    @Query("""
    SELECT d
    FROM DiagnosisEntity d
    WHERE d.visitId = :visitId and d.patientId = :patientId   ORDER BY d.visitDiagnosisId
""")
    List<DiagnosisEntity> findByVisitId(String patientId, @Param("visitId") Integer visitId);
}
