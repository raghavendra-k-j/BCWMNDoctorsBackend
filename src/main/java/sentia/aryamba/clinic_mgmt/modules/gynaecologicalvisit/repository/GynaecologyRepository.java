package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.GynaecologyEntity;

import java.util.Optional;

@Repository
public interface GynaecologyRepository  extends JpaRepository<GynaecologyEntity, Integer> {

    GynaecologyEntity findByPatientIdAndVisitId(String patientId, Integer visitId);


    Optional<GynaecologyEntity> findTopByPatientIdOrderByCreatedByDesc(String patientId);

    @Query("""
    SELECT g
    FROM GynaecologyEntity g
    WHERE g.visitId = :visitId and g.patientId = :patientId   ORDER BY g.gyneVisitId
""")
    GynaecologyEntity findByVisitId(String patientId, @Param("visitId") Integer visitId);


}
