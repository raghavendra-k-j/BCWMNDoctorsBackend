package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.DiagnosisEntity;

import java.util.List;

public interface DiagnosisRepository  extends
        JpaRepository<DiagnosisEntity, Long>,
        JpaSpecificationExecutor<DiagnosisEntity> {

    DiagnosisEntity findByVisitDiagnosisId(Integer visitDiagnosisId);

    List<DiagnosisEntity> findByPatientIdAndVisitIdAndVisitType(Long patientId, Integer visitId, String visitType);
}
