package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;

import java.util.List;
import java.util.Optional;

/**
 * Code Review: COMPLETED
 */
@Repository
public interface MeetingParticipantRepo extends JpaRepository<MeetingParticipantEntity, Long> {

    /**
     * Finds a meeting participant by their
     * {@link MeetingParticipantEntity#getMeetingParticipantId()} and {@link MeetingParticipantEntity#getPassword}
     * Code Review: COMPLETED
     */
    Optional<MeetingParticipantEntity> findByMeetingParticipantIdAndPassword(Long meetingParticipantId, String password);

    /**
     * Finds all meeting participants by the {@link MeetingParticipantEntity#getApptMeetingId}
     * Code Review: COMPLETED
     */
    List<MeetingParticipantEntity> findAllByApptMeetingId(String apptMeetingId);
}


