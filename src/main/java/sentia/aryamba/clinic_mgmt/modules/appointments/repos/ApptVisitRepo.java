package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptVisitEntity;

import java.util.List;

/**
 * Code Review: COMPLETED
 */
@Repository
public interface ApptVisitRepo extends JpaRepository<ApptVisitEntity, Long> {

    /**
     * Code Review: COMPLETED
     */
    List<ApptVisitEntity> findByApptId(Long apptId);
}
