package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;

import java.util.Optional;

@Repository
public interface ApptMeetingRepo extends JpaRepository<ApptMeetingEntity, String> {

    Optional<ApptMeetingEntity> findByApptId(Long apptId);

    Optional<ApptMeetingEntity> findFirstByApptId(Long apptId);

    Optional<ApptMeetingEntity> findByMeetingUid(String meetingUid);
}

