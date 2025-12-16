package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRescheduleEntity;

import java.util.List;

public interface ApptRescheduleRepo extends JpaRepository<ApptRescheduleEntity, Long> {
    List<ApptRescheduleEntity> findByApptIdOrderByRescheduledAtDesc(Long apptId);

    int countByApptId(Long apptId);
}
