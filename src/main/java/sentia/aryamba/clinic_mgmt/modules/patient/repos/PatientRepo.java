package sentia.aryamba.clinic_mgmt.modules.patient.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.PatientEntity;

import java.util.Optional;

@Repository
public interface PatientRepo extends JpaRepository<PatientEntity, Long>, QueryPatientsRepo {
    Optional<PatientEntity> findByFacilityIdAndBranchIdAndPatientId(Long facilityId, Long branchId, Long patientId);

    boolean existsByFacilityIdAndHospitalNo(Long facilityId, String hospitalNo);

    boolean existsByFacilityIdAndHospitalNoAndPatientIdNot(Long facilityId, String hospitalNo, Long patientId);
}