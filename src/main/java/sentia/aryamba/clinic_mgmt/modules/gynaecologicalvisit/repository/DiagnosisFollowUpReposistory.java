package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.DiagnosisFollowupEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.VisitHeaderEntity;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;

import java.util.List;

@Repository
public interface DiagnosisFollowUpReposistory  extends JpaRepository<DiagnosisFollowupEntity, Integer> {
    DiagnosisFollowupEntity findByDiagnosisFollowupId(Long diagnosisFollowupId);

    @Query("""
    SELECT df
    FROM DiagnosisFollowupEntity df
    WHERE df.visitId = :visitId and df.patientId = :patientId   ORDER BY df.diagnosisFollowupId
""")
    List<DiagnosisFollowupEntity> findByVisitId(String patientId, @Param("visitId") Integer visitId);

    List<DiagnosisFollowupEntity> findByVisitIdAndVisitDiagnosisIdOrderByCreatedAtAsc(Integer visitId, Long visitDiagnosisId);

}
