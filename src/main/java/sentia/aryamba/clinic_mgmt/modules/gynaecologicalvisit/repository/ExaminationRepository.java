package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.DiagnosisFollowupEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.ExaminationEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.VisitHeaderEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExaminationRepository  extends JpaRepository<ExaminationEntity, Integer> {


    ExaminationEntity findByPatientIdAndVisitId(String patientId, Integer visitId);


    Optional<ExaminationEntity> findExaminationByPatientIdAndVisitId(String patientId, Integer visitId);

    @Query("""
    SELECT e
    FROM ExaminationEntity e
    WHERE e.visitId = :visitId and e.patientId = :patientId   ORDER BY e.visitExaminationId
""")
    ExaminationEntity findByVisitId(String patientId, @Param("visitId") Integer visitId);
}
