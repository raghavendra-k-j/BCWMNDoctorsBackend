package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientObstetricHistoryEntity;

@Repository
public interface PatientObstetricHistoryRepo extends JpaRepository<PatientObstetricHistoryEntity, String> {
}