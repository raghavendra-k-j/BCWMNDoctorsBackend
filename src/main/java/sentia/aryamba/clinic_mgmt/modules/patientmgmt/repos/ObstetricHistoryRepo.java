package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObstetricHistoryEntity;

import java.util.List;
import java.util.Optional;


@Repository
public interface ObstetricHistoryRepo  extends JpaRepository<ObstetricHistoryEntity, Long> {
    boolean existsByBranchIdAndPatientIdAndPregnancyNo(Long branchId, String patientId,Integer pregnancyNo);

//    Optional<ObstetricHistoryEntity> findByPatientId(Long patientId);

    List<ObstetricHistoryEntity> findByPatientId(String patientId);

//    ObstetricHistoryEntity findByPatientIdAndPregnancyNo(Long patientId, Integer pregnancyNo);

    @Query("SELECT COALESCE(MAX(o.pregnancyNo), 0) FROM ObstetricHistoryEntity o WHERE o.branchId = :branchId AND o.patientId = :patientId")
    Integer findMaxPregnancyNo(Long branchId, String patientId);

    List<ObstetricHistoryEntity> findByBranchIdAndPatientId(Long branchId, String patientId);

    Optional<ObstetricHistoryEntity> findByPatientIdAndPregnancyNo(String patientId, Integer pregnancyNo);
}
