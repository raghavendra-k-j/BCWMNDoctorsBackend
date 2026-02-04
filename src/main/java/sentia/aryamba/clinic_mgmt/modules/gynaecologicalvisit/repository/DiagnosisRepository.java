package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.DiagnosisEntity;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;

import java.util.List;
import java.util.Set;

public interface DiagnosisRepository  extends
        JpaRepository<DiagnosisEntity, Long>,
        JpaSpecificationExecutor<DiagnosisEntity> {

    DiagnosisEntity findByVisitDiagnosisId(Integer visitDiagnosisId);

    List<DiagnosisEntity> findByPatientIdAndVisitIdAndVisitType(String patientId, Integer visitId, String visitType);
    List<DiagnosisEntity> findByPatientIdAndVisitId(String patientId, Integer visitId);


    @Query("""
    SELECT d
    FROM DiagnosisEntity d
    WHERE d.visitId = :visitId and d.patientId = :patientId   ORDER BY d.visitDiagnosisId
""")
    List<DiagnosisEntity> findByVisitId(String patientId, @Param("visitId") Integer visitId);


    @Query("""
    SELECT d
    FROM DiagnosisEntity d
    WHERE d.patientId = :patientId and ( d.diagnosisFinalStatus IS NULL OR d.diagnosisFinalStatus = '' )  ORDER BY d.visitDiagnosisId
""")
    List<DiagnosisEntity> findActiveDiagnosisByPatientId(String patientId);


    List<DiagnosisEntity> findByPatientIdAndVisitIdOrderByCreatedAtAsc(String patientId, Integer visitId);


    @Query("""
    SELECT d
    FROM DiagnosisEntity d
    WHERE d.patientId = :patientId
      AND d.visitId < :currentVisitId
      AND d.visitId = (
          SELECT MAX(d2.visitId)
          FROM DiagnosisEntity d2
          WHERE d2.patientId = :patientId
            AND d2.visitId < :currentVisitId order by createdAt Asc
      )
""")
    List<DiagnosisEntity> findLatestPreviousDiagnosis(
            @Param("patientId") String patientId,
            @Param("currentVisitId") Integer currentVisitId
    );


    List<DiagnosisEntity> findByPatientIdAndVisitDiagnosisIdIn(String  patientId, Set<Long> visitDiagnosisIds);


    @Query("""
SELECT d
FROM DiagnosisEntity d
WHERE d.patientId = :patientId
  AND d.visitDiagnosisId IN :ids
""")
    List<DiagnosisEntity> testFind(
            @Param("patientId") String patientId,
            @Param("ids") Set<Long> ids
    );
}
