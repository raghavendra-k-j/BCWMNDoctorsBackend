package sentia.aryamba.clinic_mgmt.modules.patientvisit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitListItemDTO;

import java.util.List;
import java.util.Optional;

@Repository
public interface VisitHistoryRepository  extends JpaRepository<VisitHistoryEntity, Integer>,
        JpaSpecificationExecutor<VisitHistoryEntity> {

    @Query(value = "SELECT COALESCE(MAX(vhis_visit_id),0) FROM visit_history WHERE patient_id = :patientId FOR UPDATE", nativeQuery = true)
    int lockAndGetMaxVisitId(@Param("patientId") String patientId);

    Optional<VisitHistoryEntity> findTopByPatientIdAndVisitId(String patientId, Integer patientPregId);

    List<VisitHistoryEntity> findByPatientId(String patientId);

    @Query("""
    SELECT v
    FROM VisitHistoryEntity v
    WHERE v.visitId = :visitId and v.patientId = :patientId ORDER BY v.visitHistoryId LIMIT 1 
""")
    VisitHistoryEntity findVisitDetails(String patientId, @Param("visitId") Integer visitId);

    @Query("""
    SELECT v
    FROM VisitHistoryEntity v
    WHERE v.patientId = :patientId
""")
    List<VisitHistoryEntity> findVisitDetails(String patientId);

    VisitHistoryEntity findByPatientIdAndVisitId(String patientId, Integer visitId);


    @Query("""
        SELECT new sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitListItemDTO(
            v.visitId,
            v.consultationMode,
            d.firstName,
            v.visitCategory,
            v.visitType,
              v.visitTime,
            v.complaints,
            v.diagnosis,
            v.followupDate,
            v.visitDate,
            v.risks,
            v.planOfManagement
          
        )
        FROM VisitHistoryEntity v
        LEFT JOIN StaffEntity d ON v.doctorId = d.staffId
        WHERE v.patientId = :patientId
        ORDER BY v.visitId DESC
    """)
    List<VisitListItemDTO> getVisitList(@Param("patientId") String patientId);

    boolean existsByPatientIdAndVisitId(String patientId, Integer visitId);
}
