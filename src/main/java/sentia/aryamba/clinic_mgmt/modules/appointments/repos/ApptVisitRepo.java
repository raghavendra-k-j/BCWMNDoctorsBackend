package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptVisitEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitInternalCategory;

import java.util.Optional;

/**
 * Code Review: COMPLETED
 */
@Repository
public interface ApptVisitRepo extends JpaRepository<ApptVisitEntity, Long> {
    Optional<ApptVisitEntity> findByApptId(Long apptId);
    Optional<ApptVisitEntity> findByPatientIdAndVisitIdAndVisitInternalCategory(String patientId, Long visitId, VisitInternalCategory visitInternalCategory);
}