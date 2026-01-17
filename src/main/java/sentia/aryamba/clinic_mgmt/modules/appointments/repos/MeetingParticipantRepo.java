package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface MeetingParticipantRepo extends JpaRepository<MeetingParticipantEntity, Long> {

    Optional<MeetingParticipantEntity> findByMeetingParticipantId(Long meetingParticipantId);
//
//    Optional<MeetingParticipantEntity> findByMeetingParticipantIdAndPassword(Long meetingParticipantId, String password);
//
//    Optional<MeetingParticipantEntity> findBySessionToken(String sessionToken);
//
    List<MeetingParticipantEntity> findAllByApptMeetingId(Long meetingId);

    Optional<MeetingParticipantEntity> findByMeetingParticipantIdAndPassword(Long meetingParticipantId, String password);
//
//    Optional<MeetingParticipantEntity> findByMeetingIdAndStaffId(Long meetingId, Long staffId);
//
//    Optional<MeetingParticipantEntity> findByMeetingIdAndPatientId(Long meetingId, Long patientId);
//
//    // Find active meeting by staff or patient
//    Optional<MeetingParticipantEntity> findByStaffIdAndIsLiveTrue(Long staffId);
//    Optional<MeetingParticipantEntity> findByPatientIdAndIsLiveTrue(Long patientId);
}


