package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.MedicalHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObsSummaryEntity;

import java.util.Optional;

@Repository
public interface ObstetricSummaryRepo  extends JpaRepository<ObsSummaryEntity, Long> {
    Optional<ObsSummaryEntity> findByPatientId(Long patientId);

    boolean existsByBranchIdAndPatientId(Long branchId, Long patientId);
}
