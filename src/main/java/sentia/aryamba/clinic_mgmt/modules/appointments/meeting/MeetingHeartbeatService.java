package sentia.aryamba.clinic_mgmt.modules.appointments.meeting;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.config.MeetingConstants;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;

import java.time.LocalDateTime;

/**
 * Service for handling meeting heartbeat requests.
 * - Updates participant presence and last active time.
 * - Returns meeting status including whether the meeting has started and the presence of all participants.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class MeetingHeartbeatService {

    private final MeetingParticipantRepo participantRepo;
    private final AppMessageSource ms;
    private final ApptMeetingRepo meetingRepo;
    private final ApptRepo apptRepo;

    @Transactional
    public MeetingStatusRes heartbeat(@NotBlank String meetingId, @NonNull @Valid HeartbeatReq req) {
        // Trim Request Data
        meetingId = StringUtils.trimToNull(meetingId);
        StringTrimmer.trimAllStringsToNull(req);

        // Destructure request data
        Long participantId = req.getParticipantId();
        String password = req.getPassword();
        String sessionToken = req.getSessionToken();
        PresenceLocation location = req.getLocation();

        // Introduce finalMeetingId for use in lambdas (meetingId was reassigned during trim, making it non-effectively-final)
        final String finalMeetingId = meetingId;

        // Fetch Participant using meetingId, participantId and password
        var participant = participantRepo.findByApptMeetingIdAndMeetingParticipantIdAndPassword(meetingId, participantId, password).orElseThrow(() -> {
            String title = ms.get(MApptMgmt.heartbeat_meeting_status_failed_title);
            HttpError error = HttpError.notFound(ms.get(MApptMgmt.heartbeat_meeting_status_not_found_detail));
            error.setCanRetry(false);
            return HttpException.fromError(title, error);
        });

        // Fetch meeting early so appointment status can be checked before session token validation
        var meeting = meetingRepo.findById(meetingId).orElseThrow(() -> {
            String message = String.format("Meeting with ID: %s not found for participantId: %s", finalMeetingId, participantId);
            return new DataIntegrityException(message).addDataItem("meetingId", finalMeetingId).addDataItem("participantId", participantId);
        });

        // Fetch appointment status early
        ApptStatus apptStatus = apptRepo.findById(meeting.getApptId())
                .map(appt -> appt.getStatus())
                .orElseThrow(() -> new DataIntegrityException("Appointment not found for meetingId: " + finalMeetingId)
                        .addDataItem("meetingId", finalMeetingId)
                        .addDataItem("apptId", meeting.getApptId()));

        // If the appointment is already completed, reject with a distinct error code so the client
        // can differentiate this from a session conflict (MEETING_SESSION_TOKEN_NOT_FOUND)
        if (ApptStatus.COMPLETED.equals(apptStatus)) {
            String title = ms.get(MApptMgmt.heartbeat_appt_completed_title);
            HttpError error = HttpError.unauthorized(ms.get(MApptMgmt.heartbeat_appt_completed_detail));
            error.setErrorCode(MApptMgmt.MEETING_APPT_COMPLETED);
            error.setCanRetry(false);
            throw HttpException.fromError(title, error);
        }

        // If the participant is trying to set presence to IN_CALL, validate session token to ensure only one active session per participant
        if (PresenceLocation.IN_CALL.equals(location)) {
            // If token is missing or doesn't match the one stored for the participant, reject the request to prevent multiple active sessions
            if (sessionToken == null || sessionToken.isBlank() || !sessionToken.equals(participant.getSessionToken())) {
                String title = ms.get(MApptMgmt.heartbeat_meeting_session_token_invalid_title);
                HttpError error = HttpError.unauthorized(ms.get(MApptMgmt.heartbeat_meeting_session_token_invalid_detail));
                error.setErrorCode(MApptMgmt.MEETING_SESSION_TOKEN_NOT_FOUND);
                error.setCanRetry(false);
                throw HttpException.fromError(title, error);
            }
        }


        // Update caller's presence
        LocalDateTime now = LocalDateTime.now();
        participant.setPresenceLocation(location);
        participant.setLastActiveAt(now);
        participant.setUpdatedAt(now);
        participantRepo.save(participant);

        // Build response
        MeetingStatusRes response = new MeetingStatusRes();
        response.setIsStarted(meeting.getStartedAt() != null);
        response.setStartedAt(meeting.getStartedAt());

        // Compute presence threshold
        LocalDateTime presenceThreshold = now.minusSeconds(MeetingConstants.PRESENCE_THRESHOLD_SECONDS);

        // Fetch all participants
        var allParticipants = participantRepo.findAllByApptMeetingId(meetingId);

        // Build List of ParticipantStatusInfo for all participants
        var participantStatuses = allParticipants.stream().map(p -> {
            ParticipantStatusInfo participantStatusInfo = new ParticipantStatusInfo();
            participantStatusInfo.setParticipantId(p.getMeetingParticipantId());
            participantStatusInfo.setRole(p.getAttendeeRole());
            participantStatusInfo.setLastActiveAt(p.getLastActiveAt());

            // Compute effective presence: stored location if active within threshold, else OFFLINE
            PresenceLocation effectiveLocation = PresenceLocation.OFFLINE;
            if (p.getPresenceLocation() != null && p.getLastActiveAt() != null && p.getLastActiveAt().isAfter(presenceThreshold)) {
                effectiveLocation = p.getPresenceLocation();
            }
            participantStatusInfo.setEffectivePresenceLocation(effectiveLocation);
            return participantStatusInfo;
        }).toList();
        response.setParticipants(participantStatuses);

        // Compute if meeting is live now: doctor effectively present in call
        boolean isLiveNow = participantStatuses
                .stream()
                .anyMatch(p -> AttendeeRole.DOCTOR.equals(p.getRole()) && PresenceLocation.IN_CALL.equals(p.getEffectivePresenceLocation()));

        response.setIsLiveNow(isLiveNow);

        // Set appointment status so clients can detect completion
        response.setApptStatus(apptStatus);

        return response;
    }
}