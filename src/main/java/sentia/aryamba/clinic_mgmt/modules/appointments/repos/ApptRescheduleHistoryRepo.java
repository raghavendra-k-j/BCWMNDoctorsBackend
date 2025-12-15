package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRescheduleHistoryEntity;

public interface ApptRescheduleHistoryRepo extends JpaRepository<ApptRescheduleHistoryEntity, Long> {
    List<ApptRescheduleHistoryEntity> findByApptIdOrderByRescheduledAtDesc(Long apptId);
    int countByApptId(Long apptId);
}
