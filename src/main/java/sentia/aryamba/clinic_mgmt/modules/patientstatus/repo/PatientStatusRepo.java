package sentia.aryamba.clinic_mgmt.modules.patientstatus.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientStatusEntity;

public interface PatientStatusRepo  extends JpaRepository<PatientStatusEntity, Long> {
    PatientStatusEntity findTopByPatientId(String patientId);
}
