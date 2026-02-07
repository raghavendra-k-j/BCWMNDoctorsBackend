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

import java.time.LocalDate;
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


    @Query(
                value = """
        SELECT vh
        FROM VisitHeaderEntity vh
         JOIN StaffEntity s ON s.staffId = vh.seenBy
        WHERE vh.patientId = :patientId
          AND (:fromDate IS NULL OR vh.visitDate >= :fromDate)
          AND (:toDate IS NULL OR vh.visitDate <= :toDate)
          AND (:consultationMode IS NULL OR vh.consultationMode = :consultationMode)
        """,
                countQuery = """
        SELECT COUNT(vh)
        FROM VisitHeaderEntity vh
         JOIN StaffEntity s ON s.staffId = vh.seenBy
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







