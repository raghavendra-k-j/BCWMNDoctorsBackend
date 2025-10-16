package sentia.aryamba.clinic_mgmt.modules.patient.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

}
