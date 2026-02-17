package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;

import java.util.List;

public interface MedicalHistoryDataRepository extends
        JpaRepository<MedicalHistoryData, Integer>,
        JpaSpecificationExecutor<MedicalHistoryData> {
    List<MedicalHistoryData> findByPatientIdAndVisitIdAndVisitType(String patientId, Integer visitId, String visitType);

    @Query("""
    SELECT m
    FROM MedicalHistoryData m
    WHERE m.visitId = :visitId and m.patientId = :patientId   ORDER BY m.medicalHistoryDataId
""")
    List<MedicalHistoryData> findByVisitId(String patientId, @Param("visitId") Integer visitId);

    List<MedicalHistoryData> findByPatientIdAndCategory(String patientId, String category);

    List<MedicalHistoryData> findByPatientIdAndVisitIdAndVisitTypeAndCategory(String patientId, Integer visitId, String visitType, String category);

    @Query("""
SELECT m
FROM MedicalHistoryData m
WHERE m.patientId = :patientId 
AND m.visitType = :visitType
""")
    List<MedicalHistoryData> findSelectedHistoryByPatient(
            @Param("patientId") String patientId, @Param("visitType") String visitType);

    List<MedicalHistoryData> findByPatientIdAndVisitTypeAndCategory(String patientId, String visitType, String category);

    @Query("""
    SELECT m
    FROM MedicalHistoryData m
    WHERE m.visitType = :visitType and m.patientId = :patientId  and m.category != 'Personal History'  ORDER BY m.medicalHistoryDataId
""")
    List<MedicalHistoryData> findMedHistoryByPatientIdAndVisitType(String patientId, @Param("visitType") String visitType);

    @Query("""
    SELECT m
    FROM MedicalHistoryData m
    WHERE m.patientId = :patientId and m.visitType = :visitType  and m.visitId = :visitId   and m.category = 'Personal History'  ORDER BY m.medicalHistoryDataId
""")
    List<MedicalHistoryData> findPersonalHistoryByPatientIdAndVisitIdAndVisitType(String patientId, @Param("visitType") String visitType,  @Param("visitId") Integer visitId);
}
