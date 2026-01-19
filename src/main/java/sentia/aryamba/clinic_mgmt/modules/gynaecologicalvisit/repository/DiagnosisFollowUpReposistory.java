package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.DiagnosisFollowupEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.VisitHeaderEntity;

@Repository
public interface DiagnosisFollowUpReposistory  extends JpaRepository<DiagnosisFollowupEntity, Integer> {
    DiagnosisFollowupEntity findByDiagnosisFollowupId(Long diagnosisFollowupId);
}
