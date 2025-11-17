package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import jakarta.validation.Valid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import java.util.Optional;

@Repository
public interface ApptPaymentRepo extends JpaRepository<ApptPaymentEntity, Long> {
	Optional<ApptPaymentEntity> findFirstByApptId(Long apptId);
}
