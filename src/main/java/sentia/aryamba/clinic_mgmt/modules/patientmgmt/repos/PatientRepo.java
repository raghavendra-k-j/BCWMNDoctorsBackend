package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;

import java.util.Optional;

@Repository
public interface PatientRepo extends JpaRepository<PatientEntity, Long>, QueryPatientsRepo {
    Optional<PatientEntity> findByFacilityIdAndBranchIdAndPatientId(Long facilityId, Long branchId, Long patientId);

    boolean existsByFacilityIdAndBranchIdAndHospitalNo(Long facilityId, Long branchId, String hospitalNo);
}