package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
   /*@Query("""
SELECT vh, ih
FROM VisitHeaderEntity vh
LEFT JOIN InvestigationHistoryEntity ih
       ON vh.visitId = ih.visitId
WHERE vh.patientId = :patientId
  AND (:fromDate IS NULL OR vh.visitDate >= :fromDate)
  AND (:toDate IS NULL OR vh.visitDate <= :toDate)
  AND (
       :scan IS NULL OR 
       :test IS NULL OR
       ih.test LIKE CONCAT('%', :scan, '%') OR
       ih.scans LIKE CONCAT('%', :test, '%')
  )
ORDER BY vh.visitDate DESC
""")
   Page<Object[]> fetchVisitSummary(
           @Param("patientId") String patientId,
           @Param("fromDate") LocalDate fromDate,
           @Param("toDate") LocalDate toDate,
           @Param("scan") String scan,
           @Param("test") String test,
           Pageable pageable
   );*/


    @Query(
            value = """
SELECT vh, ih
FROM VisitHeaderEntity vh
LEFT JOIN InvestigationHistoryEntity ih
       ON vh.visitId = ih.visitId
       OR (
            (:scan IS NULL OR ih.scans LIKE CONCAT('%', :scan, '%'))
        OR (:test IS NULL OR ih.test LIKE CONCAT('%', :test, '%'))
       )
WHERE vh.patientId = :patientId
  AND (:fromDate IS NULL OR vh.visitDate >= :fromDate)
  AND (:toDate IS NULL OR vh.visitDate <= :toDate)
ORDER BY vh.visitDate DESC
""",
            countQuery = """
SELECT COUNT(DISTINCT vh.visitId)
FROM VisitHeaderEntity vh
LEFT JOIN InvestigationHistoryEntity ih
       ON vh.visitId = ih.visitId
       OR (
            (:scan IS NULL OR ih.scans LIKE CONCAT('%', :scan, '%'))
        OR (:test IS NULL OR ih.test LIKE CONCAT('%', :test, '%'))
       )
WHERE vh.patientId = :patientId
  AND (:fromDate IS NULL OR vh.visitDate >= :fromDate)
  AND (:toDate IS NULL OR vh.visitDate <= :toDate)
"""
    )
    Page<Object[]> fetchVisitSummary(
            @Param("patientId") String patientId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("scan") String scan,
            @Param("test") String test,
            Pageable pageable
    );


        @Query(
                value = """
        SELECT vh
        FROM VisitHeaderEntity vh
        WHERE vh.patientId = :patientId
          AND (:fromDate IS NULL OR vh.visitDate >= :fromDate)
          AND (:toDate IS NULL OR vh.visitDate <= :toDate)
          AND (:consultationMode IS NULL OR vh.consultationMode = :consultationMode)
        """,
                countQuery = """
        SELECT COUNT(vh)
        FROM VisitHeaderEntity vh
        WHERE vh.patientId = :patientId
          AND (:fromDate IS NULL OR vh.visitDate >= :fromDate)
          AND (:toDate IS NULL OR vh.visitDate <= :toDate)
          AND (:consultationMode IS NULL OR vh.consultationMode = :consultationMode)
        """
        )
        Page<VisitHeaderEntity> findVisits(
                @Param("patientId") String patientId,
                @Param("fromDate") LocalDate fromDate,
                @Param("toDate") LocalDate toDate,
                @Param("consultationMode") String consultationMode,
                Pageable pageable
        );
    }







