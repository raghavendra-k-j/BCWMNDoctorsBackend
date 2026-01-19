package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.DiagnosisEntity;

public interface DiagnosisRepository  extends
        JpaRepository<DiagnosisEntity, Long>,
        JpaSpecificationExecutor<DiagnosisEntity> {

    DiagnosisEntity findByVisitDiagnosisId(Long visitDiagnosisId);
}
