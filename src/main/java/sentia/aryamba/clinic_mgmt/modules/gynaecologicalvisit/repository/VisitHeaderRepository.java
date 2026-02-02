package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.VisitHeaderEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface VisitHeaderRepository extends JpaRepository<VisitHeaderEntity, Integer> ,
        JpaSpecificationExecutor<VisitHeaderEntity> {
    Optional<VisitHeaderEntity> findByVisitHeaderId(Integer id);

    boolean existsByPatientIdAndVisitId(String patientId, Integer visitId);

    @Query(value = "SELECT COALESCE(MAX(vhea_visit_id),0) FROM visit_header WHERE patient_id = :patientId FOR UPDATE", nativeQuery = true)
    Integer lockAndGetMaxVisitId(@NotNull String patientId);

    @Query("""
    SELECT v
    FROM VisitHeaderEntity v
    WHERE v.visitId = :visitId and v.patientId = :patientId ORDER BY v.visitHeaderId LIMIT 1 
""")
    VisitHeaderEntity findGynaeVisitDetails(String patientId, @Param("visitId") Integer visitId);



   /*     @Query("""
    SELECT vh, ih
    FROM VisitHeaderEntity vh
    LEFT JOIN InvestigationHistoryEntity ih
           ON vh.visitId = ih.visitId
    WHERE vh.patientId = :patientId
      AND (:fromDate IS NULL OR vh.visitDate >= :fromDate)
      AND (:toDate IS NULL OR vh.visitDate <= :toDate)
      AND (
           :search IS NULL OR
           LOWER(ih.test) LIKE LOWER(CONCAT('%', :search, '%')) OR
           LOWER(ih.scans) LIKE LOWER(CONCAT('%', :search, '%'))
      )
    ORDER BY vh.visitDate DESC
    """)*/
   @Query("""
SELECT vh, ih
FROM VisitHeaderEntity vh
LEFT JOIN InvestigationHistoryEntity ih
       ON vh.visitId = ih.visitId
WHERE vh.patientId = :patientId
  AND (:fromDate IS NULL OR vh.visitDate >= :fromDate)
  AND (:toDate IS NULL OR vh.visitDate <= :toDate)
  AND (
       :search IS NULL OR
       ih.test LIKE CONCAT('%', :search, '%') OR
       ih.scans LIKE CONCAT('%', :search, '%')
  )
ORDER BY vh.visitDate DESC
""")
   List<Object[]> fetchVisitSummary(
           @Param("patientId") String patientId,
           @Param("fromDate") LocalDate fromDate,
           @Param("toDate") LocalDate toDate,
           @Param("search") String search
   );
    }



