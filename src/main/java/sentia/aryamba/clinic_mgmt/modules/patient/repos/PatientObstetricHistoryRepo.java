package sentia.aryamba.clinic_mgmt.modules.patient.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.PatientObstetricHistoryEntity;

@Repository
public interface PatientObstetricHistoryRepo extends JpaRepository<PatientObstetricHistoryEntity, String> {
}