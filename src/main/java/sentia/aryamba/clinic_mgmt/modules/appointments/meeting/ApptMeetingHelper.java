package sentia.aryamba.clinic_mgmt.modules.appointments.meeting;

import com.aventrix.jnanoid.jnanoid.NanoIdUtils;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.AppApptConfig;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.modules.appointments.config.MeetingConstants;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ActiveMeetingFetchPurpose;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptMeetingDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.PresenceLocation;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Helper service for managing appointment meetings.
 * Code Review: COMPLETED
 */
@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class ApptMeetingHelper {

    private static final char[] ALLOWED_CHARS = "0123456789abcdefghijklmnopqrstuvwxyz".toCharArray();
    private static final char[] PASSWORD_ALLOWED_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
    private static final int ID_LENGTH = 10;
    private static final int PASSWORD_LENGTH = 8;
    private static final Random RANDOM = new SecureRandom();
    private final ApptMeetingRepo apptMeetingRepo;
    private final MeetingParticipantRepo participantRepo;
    private final AuditHelperService auditHelperService;
    private final AppLinkService appLinkService;
    private final AppApptConfig appApptConfig;

    // #region Generate Meeting ID and Password

    /**
     * Generates a unique, secure 10-character identifier for an appointment
     * meeting.
     * Code Review: COMPLETED
     */
    public String generateMeetingId() {
        String rawId = NanoIdUtils.randomNanoId(RANDOM, ALLOWED_CHARS, ID_LENGTH);
        // Format as xxx-xxxx-xxx for better readability
        return rawId.substring(0, 3) + "-" + rawId.substring(3, 7) + "-" + rawId.substring(7, 10);
    }

    /**
     * Generates an 8-character alphanumeric password for meeting participant
     * authentication.
     * Code Review: COMPLETED
     */
    public String generateParticipantPassword() {
        return NanoIdUtils.randomNanoId(RANDOM, PASSWORD_ALLOWED_CHARS, PASSWORD_LENGTH);
    }

    // #endregion

    // #region DTO Construction

    /**
     * Constructs the ApptMeetingDto from entity and participant list.
     * Validates that exactly one Staff and one Patient exist.
     * Code Review: COMPLETED
     */
    public ApptMeetingDto buildApptMeetingDto(@NotNull ApptMeetingEntity meetingEntity,
                                              @NotNull List<MeetingParticipantEntity> participants) {
        MeetingParticipantEntity staffParticipant = null;
        MeetingParticipantEntity patientParticipant = null;
        List<MeetingParticipantEntity> guestParticipants = new ArrayList<>();

        for (MeetingParticipantEntity participant : participants) {
            // Null user type is treated as guest
            if (participant.getUserType() == null) {
                guestParticipants.add(participant);
                continue;
            }

            switch (participant.getUserType()) {
                case STAFF -> {
                    if (staffParticipant != null) {
                        throw new DataIntegrityException(
                                "Data integrity error: Multiple STAFF participants found. Only one is allowed.")
                                .addDataItem("apptMeetingId", meetingEntity.getApptMeetingId());
                    }
                    staffParticipant = participant;
                }
                case PATIENT -> {
                    if (patientParticipant != null) {
                        throw new DataIntegrityException(
                                "Data integrity error: Multiple PATIENT participants found. Only one is allowed.")
                                .addDataItem("apptMeetingId", meetingEntity.getApptMeetingId());
                    }
                    patientParticipant = participant;
                }
                default -> guestParticipants.add(participant);
            }
        }

        // Final validation to ensure required participants are present
        if (staffParticipant == null || patientParticipant == null) {
            throw new DataIntegrityException("Invalid meeting data: Missing required STAFF or PATIENT participant.")
                    .addDataItem("apptMeetingId", meetingEntity.getApptMeetingId());
        }

        return new ApptMeetingDto(meetingEntity, staffParticipant, patientParticipant, guestParticipants);
    }


    /**
     * Builds the ApptMeetingDto from entity and participant list.
     * Validates that exactly one Staff and one Patient exist.
     * Code Review: COMPLETED
     */
    public ApptMeetingDto buildApptMeetingDtoIfOnline(@NotNull ApptEntity apptEntity) {
        if (!ConsultationMode.ONLINE.equals(apptEntity.getConsultationMode()) || apptEntity.getMeetingId() == null) {
            return null;
        }
        ApptMeetingEntity meetingEntity = apptMeetingRepo.findById(apptEntity.getMeetingId()).orElseThrow();
        List<MeetingParticipantEntity> participants = participantRepo.findAllByApptMeetingId(apptEntity.getMeetingId());
        return buildApptMeetingDto(meetingEntity, participants);
    }

    // #endregion

    // #region Get Active Meeting for Staff

    /**
     * Get the currently active meeting for a staff member using the default threshold.
     * Code Review: COMPLETED
     */
    public ApptMeetingEntity getActiveMeetingForStaff(@NotNull Long staffId) {
        return getActiveMeetingForStaff(staffId, ActiveMeetingFetchPurpose.ACTIVE_MEETING);
    }

    /**
     * Get the currently active meeting for a staff member for a specific purpose.
     * Code Review: COMPLETED
     */
    public ApptMeetingEntity getActiveMeetingForStaff(@NotNull Long staffId, @NotNull ActiveMeetingFetchPurpose purpose) {
        String userId = String.valueOf(staffId);
        Optional<MeetingParticipantEntity> participantOpt;

        try {
            participantOpt = participantRepo.findByUserTypeAndUserIdAndIsLiveTrue(UserType.STAFF, userId);
        } catch (IncorrectResultSizeDataAccessException e) {
            throw new DataIntegrityException("Multiple active meeting participants found for staff ID: " + staffId);
        }
        if (participantOpt.isEmpty()) {
            return null;
        }

        MeetingParticipantEntity participant = participantOpt.get();

        long thresholdSeconds = MeetingConstants.ACTIVE_MEETING_FETCH_PRESENCE_THRESHOLD_SECONDS;
        if (purpose == ActiveMeetingFetchPurpose.UNCLOSED_NOTIFICATION) {
            thresholdSeconds = MeetingConstants.UNCLOSED_MEETING_FETCH_THRESHOLD_SECONDS;
        }

        // Interpret as not active if the last active time is older than the threshold
        LocalDateTime threshold = LocalDateTime.now().minusSeconds(thresholdSeconds);
        if (participant.getLastActiveAt() == null || participant.getLastActiveAt().isBefore(threshold)) {
            return null;
        }

        // Fetch meeting
        return apptMeetingRepo.findById(participant.getApptMeetingId()).orElseThrow(() -> {
            String message = String.format("Appointment meeting not found for apptMeetingId: %s",
                    participant.getApptMeetingId());
            return new DataIntegrityException(message);
        });
    }
    // #endregion

    // #region Granular Meeting End Methods

    /**
     * Clears session data for a single participant.
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void clearParticipantSession(
            @NotNull MeetingParticipantEntity participant,
            @NotNull LocalDateTime now,
            UserType actorType,
            String actorId) {
        var oldParticipant = participant.clone();

        participant.setSessionToken(null);
        participant.setIsLive(false);
        participant.setPresenceLocation(PresenceLocation.OFFLINE);

        // If they were technically joined, mark them as left
        if (participant.getJoinedAt() != null && participant.getLeftAt() == null) {
            participant.setLeftAt(now);
        }

        participant.setUpdatedAt(now);

        participantRepo.save(participant);
        auditHelperService.auditUpdates(participant, oldParticipant, actorType, actorId);
    }

    /**
     * Clears session data for all participants in a meeting.
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void clearAllParticipantSessions(
            @NotBlank String meetingId,
            @NotNull LocalDateTime now,
            UserType actorType,
            String actorId) {
        var participants = participantRepo.findAllByApptMeetingId(meetingId);

        if (participants.isEmpty()) {
            return;
        }

        List<AuditReq> auditReqs = new ArrayList<>();

        for (var participant : participants) {
            var oldParticipant = participant.clone();

            participant.setSessionToken(null);
            participant.setIsLive(false);
            participant.setPresenceLocation(PresenceLocation.OFFLINE);

            // If they were technically joined, mark them as left
            if (participant.getJoinedAt() != null && participant.getLeftAt() == null) {
                participant.setLeftAt(now);
            }

            participant.setUpdatedAt(now);

            AuditReq auditReq = auditHelperService.prepareAuditUpdates(participant, oldParticipant, actorType, actorId);
            if (auditReq != null)
                auditReqs.add(auditReq);
        }

        participantRepo.saveAll(participants);
        auditHelperService.doAuditBatch(auditReqs);
    }

    /**
     * Sets the endedAt timestamp on a meeting entity. Only call if meeting was
     * started.
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void setMeetingEnded(
            @NotBlank String meetingId,
            @NotNull LocalDateTime now,
            UserType actorType,
            String actorId) {
        var meeting = apptMeetingRepo.findById(meetingId)
                .orElseThrow(() -> new DataIntegrityException(
                        "Appointment meeting not found for apptMeetingId: " + meetingId));

        if (meeting.getStartedAt() == null) {
            throw new DataIntegrityException(
                    "Cannot set endedAt for a meeting that has not started. StartedAt is null.")
                    .addDataItem("apptMeetingId", meetingId);
        }

        // Clone for audit
        ApptMeetingEntity oldMeeting = meeting.clone();

        meeting.setEndedAt(now);
        meeting.setUpdatedAt(now);
        if (actorType != null && actorId != null) {
            meeting.setUpdatedByUserType(actorType);
            meeting.setUpdatedBy(actorId);
        } else {
            meeting.setUpdatedBy(null);
            meeting.setUpdatedByUserType(null);
        }

        apptMeetingRepo.save(meeting);
        auditHelperService.auditUpdates(meeting, oldMeeting, actorType, actorId);
    }

    /**
     * Checks if a meeting has been started.
     * Code Review: COMPLETED
     */
    public boolean isMeetingStarted(@NotBlank String meetingId) {
        var meeting = apptMeetingRepo.findById(meetingId).orElse(null);
        return meeting != null && meeting.getStartedAt() != null;
    }

    /**
     * Clears all session tokens for a specific user across all meetings.
     * This is a safety measure to ensure that when a user joins a new meeting,
     * all their previous session tokens are invalidated so that the heartbeat
     * service cannot validate any old session tokens.
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void clearAllSessionTokensForUser(
            @NotNull UserType userType,
            @NotBlank String userId,
            @NotNull LocalDateTime now,
            UserType actorType,
            String actorId) {
        var allParticipants = participantRepo.findAllByUserTypeAndUserId(userType, userId);

        if (allParticipants.isEmpty()) {
            return;
        }

        List<AuditReq> auditReqs = new ArrayList<>();

        for (var participant : allParticipants) {
            var oldParticipant = participant.clone();

            if (participant.getSessionToken() != null) {
                participant.setSessionToken(null);
            }

            if (Boolean.TRUE.equals(participant.getIsLive())) {
                participant.setIsLive(false);
                participant.setPresenceLocation(PresenceLocation.OFFLINE);
            }

            participant.setUpdatedAt(now);

            AuditReq auditReq = auditHelperService.prepareAuditUpdates(participant, oldParticipant, actorType, actorId);
            if (auditReq != null) {
                auditReqs.add(auditReq);
            }
        }

        if (!auditReqs.isEmpty()) {
            participantRepo.saveAll(allParticipants);
            auditHelperService.doAuditBatch(auditReqs);
        }
    }
    // #endregion

    // #region Meeting Link and Attendance Helpers

    /**
     * Gets the meeting participant for a specific user type from an appointment.
     * Returns null if meeting doesn't exist or participant not found.
     * Code Review: COMPLETED
     */
    private MeetingParticipantEntity getParticipant(Long apptId, UserType userType) {
        var meetingOpt = apptMeetingRepo.findByApptId(apptId);
        if (meetingOpt.isEmpty()) {
            return null;
        }
        var participantOpt = participantRepo.findByApptMeetingIdAndUserType(
                meetingOpt.get().getApptMeetingId(), userType);
        return participantOpt.orElse(null);
    }

    /**
     * Gets the meeting link for the doctor (staff) participant.
     * Returns null if meeting doesn't exist or doctor participant not found.
     * Code Review: COMPLETED
     */
    public String getDoctorMeetingLink(Long apptId) {
        var participant = getParticipant(apptId, UserType.STAFF);
        if (participant == null) {
            return null;
        }
        return appLinkService.getAppointmentMeetingUrl(
                participant.getApptMeetingId(),
                participant.getMeetingParticipantId(),
                participant.getPassword());
    }

    /**
     * Gets the meeting link for the patient participant.
     * Returns null if meeting doesn't exist or patient participant not found.
     * Code Review: COMPLETED
     */
    public String getPatientMeetingLink(Long apptId) {
        var participant = getParticipant(apptId, UserType.PATIENT);
        if (participant == null) {
            return null;
        }
        return appLinkService.getAppointmentMeetingUrl(
                participant.getApptMeetingId(),
                participant.getMeetingParticipantId(),
                participant.getPassword());
    }

    /**
     * Checks if the doctor has attended (joined) the meeting.
     * Returns true if the doctor participant has a non-null joinedAt timestamp.
     * Returns false if meeting doesn't exist, participant not found, or not yet joined.
     * Code Review: COMPLETED
     */
    public boolean isDoctorAttended(Long apptId) {
        var participant = getParticipant(apptId, UserType.STAFF);
        if (participant == null) {
            return false;
        }
        return participant.getJoinedAt() != null;
    }

    /**
     * Checks if the patient has attended (joined) the meeting.
     * Returns true if the patient participant has a non-null joinedAt timestamp.
     * Returns false if meeting doesn't exist, participant not found, or not yet joined.
     * Code Review: COMPLETED
     */
    public boolean isPatientAttended(Long apptId) {
        var participant = getParticipant(apptId, UserType.PATIENT);
        if (participant == null) {
            return false;
        }
        return participant.getJoinedAt() != null;
    }

    /**
     * Checks if the meeting is currently live (doctor actively in call).
     * A meeting is considered live if any STAFF participant is effectively in call,
     * meaning their presenceLocation is IN_CALL and lastActiveAt is within the presence threshold.
     * Returns false if meeting doesn't exist or no doctor is actively in call.
     * Code Review: COMPLETED
     */
    public boolean isMeetingLiveNow(@NotBlank String meetingId) {
        var participants = participantRepo.findAllByApptMeetingId(meetingId);
        if (participants.isEmpty()) {
            return false;
        }

        LocalDateTime presenceThreshold = LocalDateTime.now().minusSeconds(MeetingConstants.PRESENCE_THRESHOLD_SECONDS);

        return participants.stream()
                .anyMatch(p -> UserType.STAFF.equals(p.getUserType())
                        && PresenceLocation.IN_CALL.equals(p.getPresenceLocation())
                        && p.getLastActiveAt() != null
                        && p.getLastActiveAt().isAfter(presenceThreshold));
    }


    /**
     * Checks if modification blocking is enabled for the given user type.
     * Code Review: COMPLETED
     */
    public boolean isModifyBlockedIfMeetingLive(@NotNull UserType userType) {
        return userType.isStaff()
                ? appApptConfig.isBlockModifyIfMeetingLiveStaff()
                : appApptConfig.isBlockModifyIfMeetingLivePatient();
    }

    /**
     * Checks if the appointment has an active ONLINE meeting that is currently live.
     * Returns true only if:
     * - Appointment has ONLINE consultation mode
     * - Meeting ID exists
     * - Meeting is currently live (doctor actively in call)
     * Code Review: COMPLETED
     */
    public boolean isApptMeetingLive(@NotNull ApptEntity appt) {
        // Not ONLINE - no meeting to check
        if (!ConsultationMode.ONLINE.equals(appt.getConsultationMode())) {
            return false;
        }

        // No meeting exists
        String meetingId = appt.getMeetingId();
        if (meetingId == null) {
            return false;
        }

        // Check if meeting is live
        return isMeetingLiveNow(meetingId);
    }

    /**
     * Checks if the appointment modification should be blocked due to live meeting.
     * Combines configuration check with meeting state check.
     * Returns true if:
     * - Modification blocking is enabled for the user type, AND
     * - The appointment's meeting is currently live
     * Code Review: COMPLETED
     */
    public boolean shouldBlockModifyForLiveMeeting(@NotNull ApptEntity appt, @NotNull UserType userType) {
        // Check if validation is enabled for this user type
        if (!isModifyBlockedIfMeetingLive(userType)) {
            return false;
        }

        // Check if meeting is live
        return isApptMeetingLive(appt);
    }

    /**
     * Check if the appointment modification(cancellation/rescheduling) is blocked because of participant(primarily
     * patient has joined the meeting)
     * Returns true if the user type is PATIENT and the patient has joined the meeting
     * Code Review: COMPLETED
     */
    public boolean shouldBlockModifyForJoinedMeeting(@NotNull ApptEntity appt, @NotNull UserType userType) {
        // Staff can cancel/reschedule even if the participants has joined, so no check required
        if (UserType.STAFF.equals(userType)) {
            return false;
        }

        // If Patient attended the meeting, then block the cancellation and rescheduling
        if (UserType.PATIENT.equals(userType)) {
            return isPatientAttended(appt.getApptId());
        }

        throw new IllegalArgumentException("Unknow UserType: " + userType);
    }

    /**
     * Returns true only for patient cancellation flow when both key participants have joined
     * the online meeting at least once.
     */
    public boolean shouldBlockPatientCancellationAfterBothJoined(@NotNull ApptEntity appt, @NotNull UserType userType) {
        if (!UserType.PATIENT.equals(userType)) {
            return false;
        }
        if (!ConsultationMode.ONLINE.equals(appt.getConsultationMode()) || appt.getMeetingId() == null) {
            return false;
        }
        return haveDoctorAndPatientJoined(appt);
    }

    /**
     * Returns true when both doctor and patient have joined the appointment meeting.
     */
    public boolean haveDoctorAndPatientJoined(@NotNull ApptEntity appt) {
        if (!ConsultationMode.ONLINE.equals(appt.getConsultationMode()) || appt.getMeetingId() == null) {
            return false;
        }
        return isDoctorAttended(appt.getApptId()) && isPatientAttended(appt.getApptId());
    }

    // #endregion


}
