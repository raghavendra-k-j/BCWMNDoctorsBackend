package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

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

    /**
     * Finds which of the given IDs already exist in the database.
     * Used for efficient batch collision checking during ID generation.
     * Code Review: COMPLETED
     */
    @Query("SELECT m.meetingParticipantId FROM MeetingParticipantEntity m WHERE m.meetingParticipantId IN :ids")
    Set<Long> findExistingIdsByIdIn(@Param("ids") List<Long> ids);
}


