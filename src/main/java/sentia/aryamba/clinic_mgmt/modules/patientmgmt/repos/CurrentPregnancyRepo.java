package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.CurrentPregnancyEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.MedicalHistoryEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface CurrentPregnancyRepo  extends JpaRepository<CurrentPregnancyEntity, Long> {
    boolean existsByPatientIdAndPatientPregId(Long patientId,Integer PatientPregId);

    Optional<CurrentPregnancyEntity> findByPatientIdAndPatientPregId(Long patientId,Integer PatientPregId);

    @Query("SELECT COALESCE(MAX(c.patientPregId), 0) FROM CurrentPregnancyEntity c WHERE c.patientId = :patientId and  c.endDate Is NULL ")
    Integer findPatientCurrentPregId( Long patientId);

    @Query("SELECT COALESCE(MAX(c.patientPregId), 0) FROM CurrentPregnancyEntity c WHERE c.patientId = :patientId  ")
    Integer findPatientMaxPregId( Long patientId);

    List<CurrentPregnancyEntity> findByPatientId(Long patientId);

    Optional<CurrentPregnancyEntity> findTopByPatientIdOrderByPatientPregIdDesc(Long patientId);


//    Optional<CurrentPregnancyEntity> findByPatientIdAndPatientPregId(Long patientId,Integer PatientPregId);
}
