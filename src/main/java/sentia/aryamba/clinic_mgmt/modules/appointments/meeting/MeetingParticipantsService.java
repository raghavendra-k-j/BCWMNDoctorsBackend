package sentia.aryamba.clinic_mgmt.modules.appointments.meeting;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.config.AppApptConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.AddMeetingParticipantReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.MeetingParticipantInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.PresenceLocation;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptIdGenerator;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;



@Service
@RequiredArgsConstructor
@Validated
public class MeetingParticipantsService {

    private final ApptMeetingRepo apptMeetingRepo;
    private final ApptRepo apptRepo;
    private final MeetingParticipantRepo meetingParticipantRepo;
    private final ApptMeetingHelper meetingHelper;
    private final ApptIdGenerator apptIdGenerator;
    private final AppMessageSource ms;
    private final AppApptConfig appApptConfig;

    /**
     * Adds a guest participant to an existing meeting.
     * Generates a new participant ID and password for them.
     */
    @Transactional
    public MeetingParticipantInfo addGuestParticipant(
            @NotNull CurrentStaff staff,
            @NotBlank String meetingId,
            @Valid AddMeetingParticipantReq req
    ) {
        // Validate Meeting and Doctor Permission
        var meeting = apptMeetingRepo.findById(meetingId)
                .orElseThrow(() -> failAddGuestParticipant(HttpError.notFound(ms.get(MApptMgmt.add_guest_participant_meeting_not_found_detail))));

        var appt = apptRepo.findById(meeting.getApptId())
                .orElseThrow(() -> failAddGuestParticipant(HttpError.notFound(ms.get(MApptMgmt.add_guest_participant_meeting_not_found_detail))));

        if (!UserType.STAFF.equals(staff.getType()) || !staff.getActorId().equals(appt.getDoctorId().toString())) {
             throw failAddGuestParticipant(HttpError.forbidden(ms.get(MApptMgmt.add_guest_participant_doctor_only_detail)));
        }

        // Check Guest Limit
        long currentGuestCount = meetingParticipantRepo.findAllByApptMeetingId(meetingId).stream()
                .filter(p -> p.getUserType() == null) // Guests have null userType
                .count();

        if (currentGuestCount >= appApptConfig.getMaxGuestParticipants()) {
             throw failAddGuestParticipant(HttpError.badRequest(ms.get(MApptMgmt.add_guest_participant_limit_reached_detail, appApptConfig.getMaxGuestParticipants())));
        }

        // Create Participant Entity
        MeetingParticipantEntity participant = new MeetingParticipantEntity();
        participant.setMeetingParticipantId(apptIdGenerator.generateUniqueMeetingParticipantId());
        participant.setApptMeetingId(meetingId);
        
        // Explicitly null for guest
        participant.setUserType(null);
        participant.setUserId(null); 
        
        participant.setGuestName(req.getGuestName());
        participant.setPassword(meetingHelper.generateParticipantPassword());
        participant.setIsLive(false);

        meetingParticipantRepo.save(participant);

        return new MeetingParticipantInfo(
                participant.getMeetingParticipantId(),
                participant.getGuestName(),
                participant.getPassword(),
                participant.getUserType(),
                null,
                PresenceLocation.OFFLINE
        );
    }

    @Transactional
    public void removeGuestParticipant(
            @NotNull CurrentStaff staff,
            @NotBlank String meetingId,
            @NotNull Long participantId
    ) {
        // Validate Meeting and Doctor Permission
        var meeting = apptMeetingRepo.findById(meetingId)
                .orElseThrow(() -> failRemoveGuestParticipant(HttpError.notFound(ms.get(MApptMgmt.add_guest_participant_meeting_not_found_detail))));

        var appt = apptRepo.findById(meeting.getApptId())
                .orElseThrow(() -> failRemoveGuestParticipant(HttpError.notFound(ms.get(MApptMgmt.add_guest_participant_meeting_not_found_detail))));

        if (!UserType.STAFF.equals(staff.getType()) || !staff.getActorId().equals(appt.getDoctorId().toString())) {
             throw failRemoveGuestParticipant(HttpError.forbidden(ms.get(MApptMgmt.remove_guest_participant_doctor_only_detail)));
        }

        var participant = meetingParticipantRepo.findByMeetingParticipantIdAndApptMeetingId(participantId, meetingId)
                .orElseThrow(() -> failRemoveGuestParticipant(HttpError.notFound(ms.get(MApptMgmt.remove_guest_participant_not_found_detail))));

        meetingParticipantRepo.delete(participant);
    }

    private HttpException failAddGuestParticipant(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.add_guest_participant_failed_title), error);
    }

    private HttpException failRemoveGuestParticipant(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.remove_guest_participant_failed_title), error);
    }

}
