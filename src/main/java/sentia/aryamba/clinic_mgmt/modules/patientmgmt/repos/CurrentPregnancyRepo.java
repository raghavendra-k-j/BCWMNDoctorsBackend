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
    boolean existsByPatientIdAndPatientPregId(String patientId,Integer PatientPregId);

    Optional<CurrentPregnancyEntity> findByPatientIdAndPatientPregId(String patientId,Integer PatientPregId);

    @Query("SELECT COALESCE(MAX(c.patientPregId), 0) FROM CurrentPregnancyEntity c WHERE c.patientId = :patientId and  c.endDate Is NULL ")
    Integer findPatientCurrentPregId( String patientId);

    @Query("SELECT COALESCE(MAX(c.patientPregId), 0) FROM CurrentPregnancyEntity c WHERE c.patientId = :patientId  ")
    Integer findPatientMaxPregId( String patientId);

    List<CurrentPregnancyEntity> findByPatientId(String patientId);

    Optional<CurrentPregnancyEntity> findTopByPatientIdOrderByPatientPregIdDesc(String patientId);


//    Optional<CurrentPregnancyEntity> findByPatientIdAndPatientPregId(Long patientId,Integer PatientPregId);
}
