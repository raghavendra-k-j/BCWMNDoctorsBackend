package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;

import java.util.Optional;

@Repository
public interface PatientRepo extends JpaRepository<PatientEntity, Long>, QueryPatientsRepo {
    Optional<PatientEntity> findByFacilityIdAndBranchIdAndPatientId(Long facilityId, Long branchId, Long patientId);

    boolean existsByFacilityIdAndHospitalNo(Long facilityId, String hospitalNo);

    boolean existsByFacilityIdAndHospitalNoAndPatientIdNot(Long facilityId, String hospitalNo, Long patientId);

    boolean existsByFacilityIdAndEmail(Long facilityId, String email);

    boolean existsByFacilityIdAndEmailAndPatientIdNot(Long facilityId, String email, Long patientId);

    boolean existsByFacilityIdAndPhone(Long facilityId, String phone);

    boolean existsByFacilityIdAndPhoneAndPatientIdNot(Long facilityId, String phone, Long patientId);
}