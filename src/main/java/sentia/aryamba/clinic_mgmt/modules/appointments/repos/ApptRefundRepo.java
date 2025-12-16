package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRefundEntity;

import java.util.List;
import java.util.Optional;

/**
 * Repository for appointment refund records.
 */
@Repository
public interface ApptRefundRepo extends JpaRepository<ApptRefundEntity, Long> {

    Optional<ApptRefundEntity> findByAppointmentId(Long appointmentId);

    Optional<ApptRefundEntity> findByRefundUid(String refundUid);

    List<ApptRefundEntity> findByFacilityIdOrderByCreatedAtDesc(Long facilityId);

    @Query("SELECT COUNT(r) FROM ApptRefundEntity r WHERE r.status = 'PENDING'")
    long countPendingRefunds();

    @Query("SELECT COUNT(r) FROM ApptRefundEntity r WHERE r.status = 'FAILED'")
    long countFailedRefunds();
}
