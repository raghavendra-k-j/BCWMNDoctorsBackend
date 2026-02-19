package sentia.aryamba.clinic_mgmt.modules.patientvisit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface InvestigationHistoryRepository    extends JpaRepository<InvestigationHistoryEntity, Integer> {

    @Query("""
    SELECT i
    FROM InvestigationHistoryEntity i
    WHERE i.visitId = :visitId and i.patientId = :patientId and i.visitType = :visitType  ORDER BY i.investigationId
""")
    List<InvestigationHistoryEntity> findByVisitId(@Param("patientId")String patientId, @Param("visitId") Integer visitId, @Param("visitType") String visitType);

    @Query("""
    SELECT i
    FROM InvestigationHistoryEntity i
    WHERE  i.patientId = :patientId
""")
    List<InvestigationHistoryEntity> findByVisitId(String patientId);

    InvestigationHistoryEntity findByInvestigationId(Integer investigationId);


    @Modifying
    @Query("""
    UPDATE InvestigationHistoryEntity i
    SET i.test = '',
        i.scans = ''
    WHERE i.visitId = :visitId and i.visitType = :visitType and i.patientId = :patientId
""")
    void clearInvestigationFields(@Param("visitId") Integer visitId,@Param("visitType") String visitType,@Param("patientId") String patientId);


    List<InvestigationHistoryEntity> findByPatientIdAndVisitIdAndVisitType(String patientId, Integer visitId, String visitType);


    @Query("""
        SELECT ih
        FROM InvestigationHistoryEntity ih
        WHERE ih.visitId IN :visitIds and ih.visitType = :visitType and ih.patientId = :patientId
          AND (
               :search IS NULL OR
               ih.test LIKE CONCAT('%', :search, '%') OR
               ih.scans LIKE CONCAT('%', :search, '%')
          )
    """)
    List<InvestigationHistoryEntity> findByVisitIds(
            @Param("visitIds") Set<Integer> visitIds,
            @Param("search") String search, @Param("visitType") String visitType, @Param("patientId") String patientId
    );

    List<InvestigationHistoryEntity> findByPatientIdAndVisitTypeInAndVisitIdIn(String patientId, String[] visitType, List<Integer> visitIds);
}

