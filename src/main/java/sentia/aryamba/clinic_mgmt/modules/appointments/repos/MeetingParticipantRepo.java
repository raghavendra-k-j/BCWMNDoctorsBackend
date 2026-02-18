package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Code Review: COMPLETED
 */
@Repository
public interface MeetingParticipantRepo extends JpaRepository<MeetingParticipantEntity, Long> {


    /**
     * Counts the number of live meetings a user is currently participating in, based on their user type and ID.
     * Code Review: COMPLETED
     */
    long countByUserTypeAndUserIdAndIsLiveTrue(UserType userType, String userId);

    /**
     * Find a meeting participant by their meeting ID, participant ID, and password.
     * Code Review: COMPLETED
     */
    Optional<MeetingParticipantEntity> findByApptMeetingIdAndMeetingParticipantIdAndPassword(
            String apptMeetingId,
            Long meetingParticipantId,
            String password
    );


    /**
     * Find a live meeting participant by their user type and user ID.
     * Used to check if a user is currently in an active meeting.
     * Code Review: COMPLETED
     */
    Optional<MeetingParticipantEntity> findByUserTypeAndUserIdAndIsLiveTrue(UserType userType, String userId);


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
     * Finds a meeting participant by meeting ID and user type.
     * Used to find the doctor's participant during reschedule.
     * Code Review: COMPLETED
     */
    Optional<MeetingParticipantEntity> findByApptMeetingIdAndUserType(String apptMeetingId, UserType userType);

    /**
     * Finds which of the given IDs already exist in the database.
     * Used for efficient batch collision checking during ID generation.
     * Code Review: COMPLETED
     */
    @Query("SELECT m.meetingParticipantId FROM MeetingParticipantEntity m WHERE m.meetingParticipantId IN :ids")
    Set<Long> findExistingIdsByIdIn(@Param("ids") List<Long> ids);


    /**
     * Finds a meeting participant by their session token.
     * Code Review: COMPLETED
     */
    Optional<MeetingParticipantEntity> findBySessionToken(String sessionToken);

    /**
     * Finds a meeting participant by their meeting participant ID and appointment meeting ID.
     * Code Review: COMPLETED
     */
    Optional<MeetingParticipantEntity> findByMeetingParticipantIdAndApptMeetingId(Long meetingParticipantId, String apptMeetingId);

    /**
     * Finds all meeting participants for a specific user by user type and user ID.
     * Used to clear all session tokens for a user when joining a new meeting.
     * Code Review: COMPLETED
     */
    List<MeetingParticipantEntity> findAllByUserTypeAndUserId(UserType userType, String userId);
}


