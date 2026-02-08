package sentia.aryamba.clinic_mgmt.modules.appointments.meeting;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ActiveMeetingInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.AttendeeRole;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.MeetingDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.MeetingParticipantInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.MeetingStatusRes;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.MeetingToken;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ParticipantStatusInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.HeartbeatReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.PresenceLocation;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptPersonInfoBuilder;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;

/**
 * Service Class for Managing Meeting Related Operations
 * <li>Join</li>
 * <li>Leave</li>
 * <li>Validate Session</li>
 * <li>Get Meeting Details</li>
 * <li>Get Active Meeting</li>
 */
@Service
@RequiredArgsConstructor
@Validated
public class ApptMeetingService {

    private final ApptMeetingRepo apptMeetingRepo;
    private final MeetingParticipantRepo meetingParticipantRepo;
    private final AppMessageSource ms;
    private final ZoomTokenGenerator zoomTokenGenerator;
    private final ApptRepo apptRepo;
    private final UIDService uidService;
    private final ApptMeetingHelper meetingHelper;
    private final MeetingParticipantRepo participantRepo;
    private final AuditHelperService auditHelperService;
    private final ApptPersonInfoBuilder personInfoBuilder;

    //#region Get Active Meeting

    /**
     * Get the active meeting info for the staff member if they have an active meeting.
     * Code Review: COMPLETED
     */
    public ActiveMeetingInfo getActiveMeetingForStaff(@NotNull CurrentStaff staff) {
        var activeMeeting = meetingHelper.getActiveMeetingForStaff(staff.getId());
        if (activeMeeting == null) {
            return null;
        }
        var info = new ActiveMeetingInfo();
        info.setApptId(activeMeeting.getApptId());
        info.setApptMeetingId(activeMeeting.getApptMeetingId());

        // Fetch appointment to get patient ID
        var appt = apptRepo.findById(activeMeeting.getApptId()).orElse(null);
        if (appt != null) {
            info.setPatientId(appt.getPatientId());
        }

        return info;
    }
    //#endregion


    //#region Join Meeting

    /**
     * Join the meeting using meeting ID, participant ID, and password.
     * Code Review: COMPLETED
     */
    @Transactional
    public MeetingToken joinMeeting(@NotBlank String meetingId, @NotNull Long meetingParticipantId, @NotBlank String password) {
        // Fetch participant and meeting, validating credentials and existence
        var participant = participantRepo.findByApptMeetingIdAndMeetingParticipantIdAndPassword(meetingId, meetingParticipantId, password).orElseThrow(() -> failJoinMeeting(HttpError.notFound(ms.get(MApptMgmt.join_meeting_not_found_detail))));
        var meeting = apptMeetingRepo.findById(meetingId).orElseThrow(() -> failJoinMeeting(HttpError.notFound(ms.get(MApptMgmt.join_meeting_not_found_detail))));

        // Check if appointment is still active (not completed or cancelled)
        var appt = apptRepo.findById(meeting.getApptId()).orElseThrow(() -> failJoinMeeting(HttpError.notFound(ms.get(MApptMgmt.join_meeting_not_found_detail))));
        if (ApptStatus.COMPLETED.equals(appt.getStatus()) || ApptStatus.CANCELLED.equals(appt.getStatus())) {
            throw failJoinMeeting(HttpError.badRequest(ms.get(MApptMgmt.join_meeting_appt_not_active_detail)));
        }

        // If the user is not staff
        if (!UserType.STAFF.equals(participant.getUserType())) {
            // Do not allow joining if meeting has not started
            if (meeting.getStartedAt() == null) {
                throw failJoinMeeting(HttpError.badRequest(ms.get(MApptMgmt.join_meeting_not_started_detail)));
            }
            // Do not allow joining if meeting has ended
            if (meeting.getEndedAt() != null) {
                throw failJoinMeeting(HttpError.badRequest(ms.get(MApptMgmt.join_meeting_ended_by_host_detail)));
            }
        }
        // If user is a staff member
        else {
            // Fetch active meeting for staff and end if it exists and is different from the current meeting
            var activeMeeting = meetingHelper.getActiveMeetingForStaff(Long.parseLong(participant.getUserId()));
            if (activeMeeting != null && !activeMeeting.getApptMeetingId().equals(meetingId)) {
                // End old meeting with proper audit trail
                LocalDateTime switchNow = LocalDateTime.now();
                meetingHelper.clearAllParticipantSessions(activeMeeting.getApptMeetingId(), switchNow, UserType.STAFF, participant.getUserId());
                if (activeMeeting.getStartedAt() != null) {
                    meetingHelper.setMeetingEnded(activeMeeting.getApptMeetingId(), switchNow, UserType.STAFF, participant.getUserId());
                }
            }
        }

        // Everything looks good, proceed to join meeting

        LocalDateTime now = LocalDateTime.now();

        // If staff is joining and meeting hasn't started, set startedAt
        if (UserType.STAFF.equals(participant.getUserType())) {
            ApptMeetingEntity oldMeeting = meeting.clone();
            // Update started at only if it's not already set
            if (meeting.getStartedAt() == null) {
                meeting.setStartedAt(now);
            }
            // Update ended at to null if it's set, allowing staff to rejoin and continue the meeting
            if (meeting.getEndedAt() != null) {
                meeting.setEndedAt(null);
            }
            meeting.setUpdatedAt(now);
            meeting.setUpdatedBy(participant.getUserId());
            meeting.setUpdatedByUserType(UserType.STAFF);
            apptMeetingRepo.save(meeting);
            auditHelperService.auditUpdates(meeting, oldMeeting, UserType.STAFF, participant.getUserId());
        }

        // Update participant session info
        String uuid = uidService.generateUID();
        participant.setSessionToken(uuid);
        participant.setIsLive(true);
        participant.setPresenceLocation(PresenceLocation.IN_CALL);
        if (participant.getJoinedAt() == null) {
            participant.setJoinedAt(now);
        }
        participant.setLastActiveAt(now);
        participant.setUpdatedAt(now);
        participantRepo.save(participant);

        // Generate Meeting Token
        MeetingToken token = new MeetingToken();
        token.setMeetingParticipantId(participant.getMeetingParticipantId());
        token.setSessionId(participant.getApptMeetingId());
        token.setSessionToken(participant.getSessionToken());
        String zoomToken = zoomTokenGenerator.generateMeetingToken(participant.getApptMeetingId(), UserType.STAFF.equals(participant.getUserType()) ? ZoomRoleType.HOST : ZoomRoleType.PARTICIPANT, participant.getUserId(), now.plusHours(6));
        token.setVideoProviderToken(zoomToken);
        return token;
    }

    private HttpException failJoinMeeting(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.join_meeting_failed_title), error);
    }

    //#endregion


    //#region Leave Meeting

    /**
     * Leave the meeting associated with the given session token.
     * Code Review: COMPLETED
     */
    @Transactional
    public void leaveMeeting(@NotBlank String sessionToken) {
        var participantOpt = meetingParticipantRepo.findBySessionToken(sessionToken);
        if (participantOpt.isEmpty()) {
            // Silently ignore if participant not found,
            // This can happen if the session token is invalid or the meeting has already been ended.
            return;
        }
        var participant = participantOpt.get();
        LocalDateTime now = LocalDateTime.now();

        if (UserType.STAFF.equals(participant.getUserType())) {
            // End the meeting for everyone
            ApptMeetingEntity meeting = apptMeetingRepo.findById(participant.getApptMeetingId()).orElseThrow(() -> {
                String message = String.format("MeetingId: %s not found for participantId: %s during leaveMeeting", participant.getApptMeetingId(), participant.getMeetingParticipantId());
                return new DataIntegrityException(message).addDataItem("meetingId", participant.getApptMeetingId()).addDataItem("participantId", participant.getMeetingParticipantId());
            });
            if (meeting.getStartedAt() == null) {
                String message = String.format("MeetingId: %s has not started yet during leaveMeeting for participantId: %s", participant.getApptMeetingId(), participant.getMeetingParticipantId());
                throw new DataIntegrityException(message)
                        .addDataItem("meetingId", participant.getApptMeetingId())
                        .addDataItem("participantId", participant.getMeetingParticipantId());
            }
            // Clear all participants and set meeting as ended
            meetingHelper.clearAllParticipantSessions(meeting.getApptMeetingId(), now, UserType.STAFF, participant.getUserId());
            meetingHelper.setMeetingEnded(meeting.getApptMeetingId(), now, UserType.STAFF, participant.getUserId());
        } else {
            // Non-staff participant just leaves, don't end the meeting
            meetingHelper.clearParticipantSession(participant, now, null, null);
        }
    }
    //#endregion


    //#region Get Meeting Details
    public MeetingDetails getMeetingDetails(
            @NotBlank String meetingId,
            @NonNull Long participantId,
            @NotBlank String password) {
        // Fetch participant and meeting, validating credentials and existence
        var participant = participantRepo.findByApptMeetingIdAndMeetingParticipantIdAndPassword(meetingId, participantId, password).orElseThrow(() -> {
            String title = ms.get(MApptMgmt.get_meeting_not_found_title);
            HttpError error = HttpError.notFound(ms.get(MApptMgmt.get_meeting_details_not_found_detail));
            return HttpException.fromError(title, error);
        });
        var meeting = apptMeetingRepo.findById(meetingId).orElseThrow(() -> {
            String message = String.format("Meeting with ID: %s not found for participantId: %s", meetingId, participantId);
            return new DataIntegrityException(message).addDataItem("meetingId", meetingId).addDataItem("participantId", participantId);
        });
        var appt = apptRepo.findById(meeting.getApptId()).orElseThrow(() -> {
            String message = String.format("Appointment with ID: %s not found for meetingId: %s", meeting.getApptId(), meetingId);
            return new DataIntegrityException(message).addDataItem("apptId", meeting.getApptId()).addDataItem("meetingId", meetingId);
        });

        var meetingDetails = new MeetingDetails();
        meetingDetails.setApptId(meeting.getApptId());
        meetingDetails.setApptStatus(appt.getStatus());

        meetingDetails.setAttendeeRole(getAttendeeRole(participant));
        meetingDetails.setSessionId(appt.getMeetingId());
        meetingDetails.setMeetingParticipantId(participant.getMeetingParticipantId());

        var allParticipants = participantRepo.findAllByApptMeetingId(meetingId);

        allParticipants.stream()
                .filter(p -> p.getUserType() != null && p.getUserType().isStaff())
                .findFirst()
                .ifPresent(p -> meetingDetails.setDoctorParticipantId(p.getMeetingParticipantId()));

        allParticipants.stream()
                .filter(p -> p.getUserType() != null && p.getUserType().isPatient())
                .findFirst()
                .ifPresent(p -> meetingDetails.setPatientParticipantId(p.getMeetingParticipantId()));

        meetingDetails.setDoctorInfo(personInfoBuilder.buildApptDoctorInfo(appt.getDoctorId()));
        meetingDetails.setPatientInfo(personInfoBuilder.buildApptPatientInfo(appt.getPatientId()));

        meetingDetails.setStartsAt(appt.getStartsAt());
        meetingDetails.setEndsAt(appt.getEndsAt());
        meetingDetails.setDurationInMinutes(appt.getDurationInMinutes());
        meetingDetails.setStartedAt(meeting.getStartedAt());
        meetingDetails.setEndedAt(meeting.getEndedAt());

        boolean includePassword = AttendeeRole.DOCTOR.equals(meetingDetails.getAttendeeRole());

        var allGuests = allParticipants.stream()
                .filter(MeetingParticipantEntity::isGuest)
                .map(p -> new MeetingParticipantInfo(p.getMeetingParticipantId(), p.getGuestName(), includePassword ? p.getPassword() : null, p.getUserType()))
                .toList();
        meetingDetails.setGuests(allGuests);

        return meetingDetails;
    }

    private AttendeeRole getAttendeeRole(MeetingParticipantEntity participant) {
        if (participant.getUserType() == null) {
            return null;
        } else if (participant.getUserType().isStaff()) {
            return AttendeeRole.DOCTOR;
        } else if (participant.getUserType().isPatient()) {
            return AttendeeRole.PATIENT;
        }
        return null;
    }
    //#endregion


    //#region Heartbeat (Unified Presence Update + Status Retrieval)

    /**
     * Threshold in seconds for considering a participant as present.
     * A participant's presence is only valid if lastActiveAt is within this threshold.
     */
    private static final long PRESENCE_THRESHOLD_SECONDS = 30;

    /**
     * Unified heartbeat endpoint for pre-call and in-call pages.
     * Updates the caller's presence location and lastActiveAt, then returns the meeting status.
     * 
     * @param meetingId The meeting ID
     * @param req The heartbeat request containing participantId, password, and location
     * @return Meeting status with all participants' presence information
     */
    @Transactional
    public MeetingStatusRes heartbeat(@NotBlank String meetingId, @NonNull HeartbeatReq req) {
        Long participantId = req.getParticipantId();
        String password = req.getPassword();
        PresenceLocation location = req.getLocation();

        // Validate participant credentials and fetch participant
        var participant = participantRepo.findByApptMeetingIdAndMeetingParticipantIdAndPassword(meetingId, participantId, password).orElseThrow(() -> {
            String title = ms.get(MApptMgmt.get_meeting_status_failed_title);
            HttpError error = HttpError.notFound(ms.get(MApptMgmt.get_meeting_status_not_found_detail));
            return HttpException.fromError(title, error);
        });

        // Update caller's presence
        LocalDateTime now = LocalDateTime.now();
        participant.setPresenceLocation(location);
        participant.setLastActiveAt(now);
        participant.setUpdatedAt(now);
        participantRepo.save(participant);

        // Fetch meeting
        var meeting = apptMeetingRepo.findById(meetingId).orElseThrow(() -> {
            String message = String.format("Meeting with ID: %s not found for participantId: %s", meetingId, participantId);
            return new DataIntegrityException(message).addDataItem("meetingId", meetingId).addDataItem("participantId", participantId);
        });

        // Build response
        MeetingStatusRes response = new MeetingStatusRes();
        response.setIsStarted(meeting.getStartedAt() != null);
        response.setStartedAt(meeting.getStartedAt());

        // Fetch all participants and compute effective presence
        LocalDateTime presenceThreshold = now.minusSeconds(PRESENCE_THRESHOLD_SECONDS);

        var allParticipants = participantRepo.findAllByApptMeetingId(meetingId);
        var participantStatuses = allParticipants.stream()
                .map(p -> {
                    ParticipantStatusInfo info = new ParticipantStatusInfo();
                    info.setParticipantId(p.getMeetingParticipantId());
                    info.setRole(getAttendeeRole(p));
                    info.setLastActiveAt(p.getLastActiveAt());

                    // Compute effective presence: stored location if active within threshold, else OFFLINE
                    PresenceLocation effectiveLocation = PresenceLocation.OFFLINE;
                    if (p.getPresenceLocation() != null 
                            && p.getLastActiveAt() != null 
                            && p.getLastActiveAt().isAfter(presenceThreshold)) {
                        effectiveLocation = p.getPresenceLocation();
                    }
                    info.setPresenceLocation(effectiveLocation);

                    return info;
                })
                .toList();

        response.setParticipants(participantStatuses);

        // Compute isLiveNow: true if doctor is currently IN_CALL (active within threshold)
        boolean isLiveNow = participantStatuses.stream()
                .anyMatch(p -> AttendeeRole.DOCTOR.equals(p.getRole()) 
                        && PresenceLocation.IN_CALL.equals(p.getPresenceLocation()));
        response.setIsLiveNow(isLiveNow);

        return response;
    }
    //#endregion
}