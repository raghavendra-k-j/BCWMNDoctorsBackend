package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface MeetingParticipantRepo extends JpaRepository<MeetingParticipantEntity, String> {

    Optional<MeetingParticipantEntity> findByMeetingParticipantId(String meetingParticipantId);

    Optional<MeetingParticipantEntity> findBySessionToken(String sessionToken);

    Optional<MeetingParticipantEntity> findByMeetingParticipantIdAndSessionToken(String meetingParticipantId, String sessionToken);

    List<MeetingParticipantEntity> findByMeetingId(Long meetingId);

    Optional<MeetingParticipantEntity> findByMeetingIdAndStaffId(Long meetingId, Long staffId);

    Optional<MeetingParticipantEntity> findByMeetingIdAndPatientId(Long meetingId, Long patientId);
}


