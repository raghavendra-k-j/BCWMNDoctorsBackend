package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.DiagnosisEntity;

import java.util.List;
import java.util.Set;

public interface DiagnosisRepository  extends
        JpaRepository<DiagnosisEntity, Long>,
        JpaSpecificationExecutor<DiagnosisEntity> {

    List<DiagnosisEntity> findByPatientIdAndVisitIdAndVisitTypeAndIsActiveTrue(String patientId, Integer visitId, String visitType);


    @Query("""
    SELECT d
    FROM DiagnosisEntity d
    WHERE d.visitId = :visitId and d.patientId = :patientId  AND d.isActive = true  ORDER BY d.visitDiagnosisId
""")
    List<DiagnosisEntity> findByVisitId(String patientId, @Param("visitId") Integer visitId);


    @Query("""
    SELECT d
    FROM DiagnosisEntity d
    WHERE d.patientId = :patientId and d.visitId < :visitId and    d.isActive = true and
    (( d.diagnosisFinalStatus IS NULL OR d.diagnosisFinalStatus = '' )  
       or (  ( d.diagnosisFinalStatus = 'RESOLVED' or d.diagnosisFinalStatus = 'Ruled-Out') and d.diagnosisFinalVisitId is not null and d.diagnosisFinalVisitId = :visitId )  )
      ORDER BY d.visitDiagnosisId
""")
    List<DiagnosisEntity> findActiveDiagnosisByPatientId(String patientId, Integer visitId);


    /*@Query("""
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
""")*/
    @Query("""
    SELECT d
    FROM DiagnosisEntity d
    WHERE d.patientId = :patientId
      AND d.visitId < :currentVisitId  AND d.isActive = true

""")
    List<DiagnosisEntity> findLatestPreviousDiagnosis(
            @Param("patientId") String patientId,
            @Param("currentVisitId") Integer currentVisitId
    );


    List<DiagnosisEntity> findByPatientIdAndVisitDiagnosisIdInAndIsActiveTrue(String  patientId, Set<Long> visitDiagnosisIds);


    @Query("""
    SELECT d
    FROM DiagnosisEntity d
    WHERE d.patientId = :patientId and visitId <= :visitId and   d.isActive = true and
    (( d.diagnosisFinalStatus IS NULL OR d.diagnosisFinalStatus = '' )  
       or (  ( d.diagnosisFinalStatus = 'RESOLVED' or d.diagnosisFinalStatus = 'Ruled-Out') and d.diagnosisFinalVisitId is not null and d.diagnosisFinalVisitId = :visitId )  )
      ORDER BY d.visitDiagnosisId
""")
    List<DiagnosisEntity> findDiagnosisByPatientIdAndVisitId(String patientId, Integer visitId);

    DiagnosisEntity findByPatientIdAndVisitDiagnosisIdAndIsActiveTrue(String patientId, Long visitDiagnosisId);
}
