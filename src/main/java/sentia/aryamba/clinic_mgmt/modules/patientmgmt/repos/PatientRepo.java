package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepo extends JpaRepository<PatientEntity, String>, QueryPatientsRepo {
    Optional<PatientEntity> findByFacilityIdAndBranchIdAndPatientId(Long facilityId, Long branchId, String patientId);



    boolean existsByFacilityIdAndHospitalNo(Long facilityId, String hospitalNo);

    boolean existsByFacilityIdAndHospitalNoAndPatientIdNot(Long facilityId, String hospitalNo, String patientId);

    boolean existsByFacilityIdAndEmail(Long facilityId, String email);

    boolean existsByFacilityIdAndEmailAndPatientIdNot(Long facilityId, String email, String patientId);

    boolean existsByFacilityIdAndPhone(Long facilityId, String phone);

    boolean existsByFacilityIdAndPhoneAndPatientIdNot(Long facilityId, String phone, String patientId);

    @Query("SELECT COALESCE(MAX(o.patientId), 0) FROM PatientEntity o WHERE o.facilityId = :facilityId ")
    Long findMaxPatientId(Long facilityId);

    @Query(value = """
    SELECT o.patient_id
    FROM patient o
    WHERE o.facility_id = :facilityId
      AND o.patient_id LIKE CONCAT(:prefix, '%')
    ORDER BY CAST(SUBSTRING(o.patient_id, LENGTH(:prefix) + 1) AS UNSIGNED) DESC
    LIMIT 1
    """, nativeQuery = true)
    String findLatestPatientId(
            @Param("facilityId") Long facilityId,
            @Param("prefix") String prefix
    );

    Optional<PatientEntity> findFirstByFacilityIdAndEmailIgnoreCase(Long facilityId, String email);

    Optional<PatientEntity> findFirstByFacilityIdAndPhone(Long facilityId, String phone);

    Optional<PatientEntity> findByFacilityIdAndPatientId(Long facilityId, String patientId);

    @Query("select p.hospitalNo from PatientEntity p where p.id = :patientId")
    String findHospitalNoByPatientId(@Param("patientId") String patientId);

    @Query("select p.dob from PatientEntity p where p.patientId = :patientId")
    LocalDate findDobByPatientId(@Param("patientId") String patientId);
    Optional<PatientEntity> findByFacilityIdAndPatientIdAndIsActiveTrue(@NotNull Long facilityId, @NotNull String patientId);

    @Query("SELECT p FROM PatientEntity p WHERE p.patientId = :patientId AND p.isActive = true")
    Optional<PatientEntity> findByPatientIdAndIsActiveTrue(String patientId);

    Optional<PatientEntity> findByPatientId(String patientId);

    boolean existsByFacilityIdAndPatientId(Long facilityId, String patientId);

    /**
     * Find all patients by their IDs, returning only patientId and name.
     * Used for batch loading patient actors to avoid N+1 queries.
     */
    @Query("SELECT p FROM PatientEntity p WHERE p.patientId IN :patientIds")
    List<PatientEntity> findAllByPatientIdIn(@Param("patientIds") Collection<String> patientIds);

    Optional<PatientEntity> findFirstByEmailOrPhone(String recipient, String recipient1);
}