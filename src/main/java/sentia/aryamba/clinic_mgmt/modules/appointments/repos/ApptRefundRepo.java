package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRefundEntity;

/**
 * Repository for appointment refund records.
 */
@Repository
public interface ApptRefundRepo extends JpaRepository<ApptRefundEntity, Long> {
    Optional<ApptRefundEntity> findByApptId(Long apptId);
}
