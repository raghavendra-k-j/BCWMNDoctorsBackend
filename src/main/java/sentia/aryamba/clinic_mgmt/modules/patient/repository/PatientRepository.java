package sentia.aryamba.clinic_mgmt.modules.patient.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;

import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<PatientEntity, Long> {

    Page<Patient> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(String name, String email,String phonePrimary, Pageable pageable);

    Optional<Object> findByPatientId(Long womanId);

    Optional<PatientEntity> findByFacilityIdAndBranchIdAndPatientId(Long facilityId, Long branchId, Long womanId);
}
