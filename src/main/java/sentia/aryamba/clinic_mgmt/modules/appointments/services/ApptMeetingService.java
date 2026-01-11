package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.meeting.models.ZoomRoleType;
import sentia.aryamba.clinic_mgmt.modules.meeting.models.ZoomTokenReq;
import sentia.aryamba.clinic_mgmt.modules.meeting.services.ZoomTokenGenerator;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class ApptMeetingService {

    private final ApptMeetingRepo apptMeetingRepo;
    private final MeetingParticipantRepo meetingParticipantRepo;
    private final AppMessageSource ms;
    private final ZoomTokenGenerator zoomTokenGenerator;
    private final ApptRepo apptRepo;
    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final PatientRepo patientRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final UIDService uidService;

    //#region Meeting Details by Token
    /**
     * Get meeting details by session token.
     */
    public MeetingDetails getMeetingDetailsByToken(@NotBlank String sessionToken) {
        var participant = getParticipantByToken(sessionToken);
        var meeting = apptMeetingRepo.findById(participant.getMeetingId()).orElseThrow();
        var appt = apptRepo.findById(meeting.getApptId()).orElseThrow();
        var slot = doctorSlotRepo.findById(appt.getSlotId()).orElseThrow();

        var staff = staffRepo.findById(appt.getDoctorId()).orElseThrow();
        var doctor = doctorRepo.findById(appt.getDoctorId()).orElseThrow();
        var patient = patientRepo.findById(appt.getPatientId()).orElseThrow();

        var details = new MeetingDetails();
        details.setApptId(appt.getApptId());
        details.setApptStatus(appt.getStatus());
        details.setSessionId(getMeetingSessionId(meeting.getApptMeetingId()));
        details.setAttendeeRole(getAttendeeRole(participant));
        details.setMeetingParticipantId(participant.getMeetingParticipantId());

        details.setDoctorInfo(mapToDoctorInfo(staff, doctor));
        details.setPatientInfo(mapToPatientInfo(patient));

        details.setStartsAt(slot.getStartsAt());
        details.setEndsAt(slot.getEndsAt());
        details.setDurationInMinutes(slot.getDurationInMinutes());

        return details;
    }
    //#endregion


    //#region Meeting Token Generation (Join Flow)
    /**
     * Generate meeting token - this is the JOIN action.
     * Regenerates session token (invalidating old one), sets joinedAt, and returns Zoom JWT + new session token.
     */
    public MeetingToken generateMeetingToken(@NotBlank String sessionToken) {
        var participant = getParticipantByToken(sessionToken);
        var meeting = apptMeetingRepo.findById(participant.getMeetingId()).orElseThrow();

        // Set meeting startedAt if this is the first join
        if (meeting.getStartedAt() == null) {
            meeting.setStartedAt(LocalDateTime.now());
            apptMeetingRepo.save(meeting);
        }

        // Generate new session token (invalidates old one)
        String newSessionToken = uidService.generateUID();
        participant.setSessionToken(newSessionToken);
        participant.setJoinedAt(LocalDateTime.now());
        participant.setLeftAt(null);
        participant.setLastActiveAt(LocalDateTime.now());
        meetingParticipantRepo.save(participant);

        // Generate Zoom JWT
        var role = participant.getStaffId() != null ? ZoomRoleType.HOST : ZoomRoleType.PARTICIPANT;
        var req = new ZoomTokenReq();
        req.setSessionId(getMeetingSessionId(meeting.getApptMeetingId()));
        req.setRoleType(role);
        req.setExp(LocalDateTime.now().plusDays(1));
        req.setUserIdentity(participant.getMeetingParticipantId());

        var zoomToken = zoomTokenGenerator.generateMeetingToken(req);

        var result = new MeetingToken();
        result.setSessionId(req.getSessionId());
        result.setToken(zoomToken);
        result.setSessionToken(newSessionToken);
        result.setMeetingParticipantId(participant.getMeetingParticipantId());
        return result;
    }
    //#endregion


    //#region Session Validation (Polling)
    /**
     * Validate session token - for client polling.
     * Returns validity and updates lastActiveAt if valid.
     */
    public ValidateSessionRes validateSession(@NotBlank String sessionToken) {
        var participantOpt = meetingParticipantRepo.findBySessionToken(sessionToken);
        var res = new ValidateSessionRes();
        
        if (participantOpt.isEmpty()) {
            res.setValid(false);
            return res;
        }

        var participant = participantOpt.get();
        participant.setLastActiveAt(LocalDateTime.now());
        meetingParticipantRepo.save(participant);

        res.setValid(true);
        res.setLastActiveAt(participant.getLastActiveAt());
        return res;
    }
    //#endregion


    //#region Leave Session
    /**
     * Leave session - sets leftAt timestamp.
     */
    public void leaveSession(@NotBlank String sessionToken) {
        var participant = getParticipantByToken(sessionToken);
        participant.setLeftAt(LocalDateTime.now());
        participant.setSessionToken(null);
        meetingParticipantRepo.save(participant);
    }
    //#endregion


    //#region Add Participant (Guest)
    /**
     * Add a guest participant to the meeting.
     */
    public MeetingParticipantInfo addParticipant(Long meetingId, Long staffId, Long patientId) {
        var meeting = apptMeetingRepo.findById(meetingId)
                .orElseThrow(() -> HttpException.fromError(
                        HttpError.notFound(ms.get(MError.resource_not_found_title), ms.get(MError.resource_not_found_details))
                ));

        var participant = MeetingParticipantEntity.builder()
                .meetingParticipantId(uidService.generateUID())
                .meetingId(meetingId)
                .staffId(staffId)
                .patientId(patientId)
                .sessionToken(uidService.generateUID())
                .build();
        meetingParticipantRepo.save(participant);

        return new MeetingParticipantInfo(
                participant.getMeetingParticipantId(),
                participant.getStaffId(),
                participant.getPatientId(),
                participant.getSessionToken()
        );
    }
    //#endregion


    //#region Helpers
    private MeetingParticipantEntity getParticipantByToken(String sessionToken) {
        return meetingParticipantRepo.findBySessionToken(sessionToken)
                .orElseThrow(() -> HttpException.fromError(
                        HttpError.notFound(ms.get(MError.resource_not_found_title), ms.get(MError.resource_not_found_details))
                ));
    }

    private AttendeeRole getAttendeeRole(MeetingParticipantEntity participant) {
        if (participant.getStaffId() != null) {
            return AttendeeRole.DOCTOR;
        } else if (participant.getPatientId() != null) {
            return AttendeeRole.PATIENT;
        } else {
            return AttendeeRole.CO_PARTICIPANT; // Guest
        }
    }

    private String getMeetingSessionId(Long apptMeetingId) {
        return apptMeetingId.toString();
    }
    //#endregion


    //#region DTO Mappers
    private MeetingDoctorInfo mapToDoctorInfo(sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity staff,
                                               sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity doctor) {
        var info = new MeetingDoctorInfo();
        info.setDoctorId(staff.getStaffId());
        info.setFirstName(staff.getFirstName());
        info.setLastName(staff.getLastName());
        info.setUsername(staff.getUsername());
        info.setEmail(staff.getEmail());
        info.setPhone(staff.getPhone());
        info.setProfilePictureUrl(staff.getProfilePictureUrl());
        info.setShowProfilePicture(staff.getShowProfilePicture());
        info.setSpeciality(doctor.getSpeciality());
        info.setYearsOfExperience(doctor.getYearsOfExperience());
        return info;
    }

    private MeetingPatientInfo mapToPatientInfo(sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity patient) {
        var info = new MeetingPatientInfo();
        info.setPatientId(patient.getPatientId());
        info.setName(patient.getName());
        info.setEmail(patient.getEmail());
        info.setPhone(patient.getPhone());
        info.setPhoneSecondary(patient.getPhoneSecondary());
        info.setProfilePictureUrl(patient.getProfilePictureUrl());
        return info;
    }
    //#endregion
}