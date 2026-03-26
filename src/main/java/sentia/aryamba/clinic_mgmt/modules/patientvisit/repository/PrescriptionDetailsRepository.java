package sentia.aryamba.clinic_mgmt.modules.patientvisit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;

import java.util.List;

@Repository
public interface PrescriptionDetailsRepository   extends JpaRepository<PrescriptionDetailsEntity, Integer> {

    @Query("""
    SELECT p
    FROM PrescriptionDetailsEntity p
    WHERE p.visitId = :visitId and p.patientId = :patientId AND  p.visitType = :visitType AND ( p.isCurrentMedication is null OR p.isCurrentMedication = false)  AND p.isActive = true ORDER BY p.presscriptionId
""")
    List<PrescriptionDetailsEntity> findByVisitId(String patientId, @Param("visitId") Integer visitId, @Param("visitType") String visitType);


    @Query("""
    SELECT p
    FROM PrescriptionDetailsEntity p
    WHERE p.patientId = :patientId  AND p.isActive = true
""")
    List<PrescriptionDetailsEntity> findByVisitId(String patientId);


    PrescriptionDetailsEntity findByPresscriptionId(Integer presscriptionId);

    List<PrescriptionDetailsEntity> findByPatientIdAndVisitIdAndVisitTypeAndIsActiveTrue(String patientId, Integer visitId, String visitType);

    List<PrescriptionDetailsEntity> findByPatientIdAndVisitIdAndVisitTypeAndIsCurrentMedicationTrueAndIsActiveTrue(String patientId, Integer visitId, String visitType);

    List<PrescriptionDetailsEntity> findByPatientIdAndVisitTypeAndIsCurrentMedicationTrueAndIsActiveTrue(String patientId, String visitType);


    @Query("""
SELECT p
FROM PrescriptionDetailsEntity p
WHERE p.patientId = :patientId
  AND p.isCurrentMedication = true 
  AND p.visitType = :visitType  AND p.isActive = true
""")
    List<PrescriptionDetailsEntity> findCurrentMedications(
            @Param("patientId") String patientId , @Param("visitType") String visitType);


    PrescriptionDetailsEntity findByPatientIdAndPresscriptionIdAndIsActiveTrue(String patientId, Integer  presscriptionId);


}
