package sentia.aryamba.clinic_mgmt.modules.patient.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;

import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    Page<Patient> findByWomanNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhonePrimaryContainingIgnoreCase(String name, String email,String phonePrimary, Pageable pageable);

    Optional<Object> findByWomanId(String womanId);

    Patient findByFacilityIdAndBranchIdAndWomanId(Long facilityId, Long branchId, String womanId);
}
