package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.CurrentPregnancyEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientStatusEntity;

public interface PatientStatusRepo  extends JpaRepository<PatientStatusEntity, Long> {
}
