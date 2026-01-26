package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptCancellationEntity;

import java.util.Optional;

public interface ApptCancellationRepo extends JpaRepository<ApptCancellationEntity, Long> {
    Optional<ApptCancellationEntity> findByApptId(Long apptId);
}