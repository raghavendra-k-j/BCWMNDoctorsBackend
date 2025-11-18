package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.MedicalHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientMedicalHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.MedicalHistoryListItem;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.specs.QueryMedicalHistorySpecs;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.specs.QueryPatientsSpecs;

import java.util.Optional;

@Repository
public interface PatientMedicalHistoryRepo extends JpaRepository<MedicalHistoryEntity, Long> {

    boolean existsByBranchIdAndPatientId(Long branchId, Long patientId);
    Optional<MedicalHistoryEntity> findByPatientId(Long patientId);

//    Optional<MedicalHistoryListItem> findByPatientId(Long patientId);

}