package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.MedicalHistoryEntity;

import java.util.Optional;

@Repository
public interface MedicalHistoryRepo extends JpaRepository<MedicalHistoryEntity, Long> {

    boolean existsByBranchIdAndPatientId(Long branchId, String patientId);
    Optional<MedicalHistoryEntity> findByPatientId(String patientId);

    Optional<MedicalHistoryEntity> findByBranchIdAndPatientId(Long branchId, String patientId);

//    Optional<MedicalHistoryEntity> findByAllergies(String allergies);
}