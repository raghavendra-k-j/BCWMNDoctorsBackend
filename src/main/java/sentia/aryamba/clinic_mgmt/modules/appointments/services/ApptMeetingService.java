package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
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
import java.util.Optional;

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
    private final ApptMeetingHelper apptMeetingHelper;

    //#region Meeting Details by UID

    /**
     * Get meeting details by meeting UID, participant ID, and password.
     * Validates credentials and that the participant belongs to the meeting.
     */
    public MeetingDetails getMeetingDetailsByUid(@NotBlank String meetingUid, Long participantId, @NotBlank String password) {
        var meeting = getMeetingByUid(meetingUid);
        var participant = getParticipantByIdAndPassword(participantId, password);

        // Security: Validate participant belongs to this meeting
        if (!meeting.getApptMeetingId().equals(participant.getApptMeetingId())) {
            throw HttpException.fromError(
                    HttpError.forbidden(ms.get(MApptMgmt.meeting_access_denied_title), ms.get(MApptMgmt.meeting_invalid_participant_detail))
            );
        }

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
     * Blocks if user is already in an active meeting.
     * Regenerates session token (invalidating old one), sets joinedAt and isLive=true, and returns Zoom JWT + new session token.
     */
    public MeetingToken generateMeetingToken(@NotBlank String sessionToken) {
        var participant = getParticipantByToken(sessionToken);
        var meeting = apptMeetingRepo.findById(participant.getApptMeetingId()).orElseThrow();

        // Check if user is already in an active meeting (block join)
        checkNotAlreadyInMeeting(participant);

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
        participant.setIsLive(true);
        meetingParticipantRepo.save(participant);

        // Generate Zoom JWT
//        var role = participant.getStaffId() != null ? ZoomRoleType.HOST : ZoomRoleType.PARTICIPANT;
        var req = new ZoomTokenReq();
        req.setSessionId(getMeetingSessionId(meeting.getApptMeetingId()));
//        req.setRoleType(role);
        req.setExp(LocalDateTime.now().plusDays(1));
        req.setUserIdentity(String.valueOf(participant.getMeetingParticipantId()));

        var zoomToken = zoomTokenGenerator.generateMeetingToken(req);

        var result = new MeetingToken();
        result.setSessionId(req.getSessionId());
        result.setToken(zoomToken);
        result.setSessionToken(newSessionToken);
        result.setMeetingParticipantId(participant.getMeetingParticipantId());
        return result;
    }

    /**
     * Checks if the participant's user (staff or patient) is already in an active meeting.
     * Throws exception if already live in another meeting.
     */
    private void checkNotAlreadyInMeeting(MeetingParticipantEntity participant) {
        Optional<MeetingParticipantEntity> activeParticipant = Optional.empty();

//        if (participant.getStaffId() != null) {
//            activeParticipant = meetingParticipantRepo.findByStaffIdAndIsLiveTrue(participant.getStaffId());
//        } else if (participant.getPatientId() != null) {
//            activeParticipant = meetingParticipantRepo.findByPatientIdAndIsLiveTrue(participant.getPatientId());
//        }

        // If found and it's a different participant record (different meeting)
        if (activeParticipant.isPresent() &&
                !activeParticipant.get().getMeetingParticipantId().equals(participant.getMeetingParticipantId())) {
            throw HttpException.fromError(
                    HttpError.conflict(ms.get(MApptMgmt.meeting_already_in_meeting_title), ms.get(MApptMgmt.meeting_already_in_meeting_detail))
            );
        }
    }
    //#endregion


    //#region Meeting Token Generation by Credentials (Direct Join)

    /**
     * Generate meeting token using meetingUid, participantId, and password.
     * This is the direct JOIN action that combines authentication and token generation.
     * Validates credentials, blocks if user is already in an active meeting,
     * and returns Zoom JWT + session token.
     */
    public MeetingToken generateMeetingTokenByCredentials(@NotBlank String meetingUid, Long participantId, @NotBlank String password) {
        var meeting = getMeetingByUid(meetingUid);
        var participant = getParticipantByIdAndPassword(participantId, password);

        // Security: Validate participant belongs to this meeting
        if (!meeting.getApptMeetingId().equals(participant.getApptMeetingId())) {
            throw HttpException.fromError(
                    HttpError.forbidden(ms.get(MApptMgmt.meeting_access_denied_title), ms.get(MApptMgmt.meeting_invalid_participant_detail))
            );
        }

        // Check if user is already in an active meeting (block join)
        checkNotAlreadyInMeeting(participant);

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
        participant.setIsLive(true);
        meetingParticipantRepo.save(participant);

        // Generate Zoom JWT
        var role = participant.getUserType() != null && participant.getUserType().isStaff()
                ? ZoomRoleType.HOST
                : ZoomRoleType.PARTICIPANT;
        var req = new ZoomTokenReq();
        req.setRoleType(role);
        req.setSessionId(getMeetingSessionId(meeting.getApptMeetingId()));
        req.setExp(LocalDateTime.now().plusDays(1));
        req.setUserIdentity(String.valueOf(participant.getMeetingParticipantId()));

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
//        var participantOpt = meetingParticipantRepo.findBySessionToken(sessionToken);
//        var res = new ValidateSessionRes();
//
//        if (participantOpt.isEmpty()) {
//            res.setValid(false);
//            return res;
//        }
//
//        var participant = participantOpt.get();
//        participant.setLastActiveAt(LocalDateTime.now());
//        meetingParticipantRepo.save(participant);
//
//        res.setValid(true);
//        res.setLastActiveAt(participant.getLastActiveAt());
//        return res;
        return null;
    }
    //#endregion


    //#region Leave Session

    /**
     * Leave session - sets leftAt timestamp, clears session token, and sets isLive=false.
     */
    public void leaveSession(@NotBlank String sessionToken) {
        var participant = getParticipantByToken(sessionToken);
        participant.setLeftAt(LocalDateTime.now());
        participant.setSessionToken(null);
        participant.setIsLive(false);
        meetingParticipantRepo.save(participant);
    }
    
    //#endregion


    //#region Add Participant (Guest)

    /**
     * Add a guest participant to the meeting.
     */
    public MeetingParticipantInfo addParticipant(Long meetingId, Long staffId, String patientId) {
        apptMeetingRepo.findById(meetingId)
                .orElseThrow(() -> HttpException.fromError(
                        HttpError.notFound(ms.get(MError.resource_not_found_title), ms.get(MError.resource_not_found_details))
                ));

//        String password = this.apptMeetingHelper.generateParticipantPassword();
//        var participant = MeetingParticipantEntity.builder()
//                .apptMeetingId(meetingId)
//                .password(password)
//                .staffId(staffId)
//                .patientId(patientId)
//                .sessionToken(uidService.generateUID())
//                .build();
//        var savedParticipant = meetingParticipantRepo.save(participant);
//
//        return new MeetingParticipantInfo(
//                savedParticipant.getMeetingParticipantId(),
//                savedParticipant.getPassword(),
//                savedParticipant.getStaffId(),
//                savedParticipant.getPatientId(),
//                savedParticipant.getSessionToken()
//        );
        return null;
    }
    //#endregion


    //#region Active Meeting Management

    /**
     * Get the currently active meeting for the authenticated user.
     * Returns null if user is not in any active meeting.
     */
    public ActiveMeetingInfo getActiveMeeting(Long staffId, String patientId) {
        Optional<MeetingParticipantEntity> activeParticipant = Optional.empty();

//        if (staffId != null) {
//            activeParticipant = meetingParticipantRepo.findByStaffIdAndIsLiveTrue(staffId);
//        } else if (patientId != null) {
//            activeParticipant = meetingParticipantRepo.findByPatientIdAndIsLiveTrue(patientId);
//        }

        if (activeParticipant.isEmpty()) {
            return null;
        }

        var participant = activeParticipant.get();
        var meeting = apptMeetingRepo.findById(participant.getApptMeetingId()).orElse(null);
        if (meeting == null) {
            return null;
        }

        return new ActiveMeetingInfo(
                meeting.getApptId(),
                meeting.getApptMeetingId(),
                participant.getLastActiveAt()
        );
    }

    /**
     * Force end the current active meeting session for the user.
     * Sets isLive=false, clears sessionToken, and sets leftAt.
     * Returns true if a session was ended, false if no active session was found.
     */
    public boolean forceEndMeeting(Long staffId, String patientId) {
        Optional<MeetingParticipantEntity> activeParticipant = Optional.empty();

//        if (staffId != null) {
//            activeParticipant = meetingParticipantRepo.findByStaffIdAndIsLiveTrue(staffId);
//        } else if (patientId != null) {
//            activeParticipant = meetingParticipantRepo.findByPatientIdAndIsLiveTrue(patientId);
//        }
//
//        if (activeParticipant.isEmpty()) {
//            return false;
//        }

        var participant = activeParticipant.get();
        participant.setIsLive(false);
        participant.setSessionToken(null);
        participant.setLeftAt(LocalDateTime.now());
        meetingParticipantRepo.save(participant);
        return true;
    }
    //#endregion


    //#region Helpers
    private ApptMeetingEntity getMeetingByUid(String meetingUid) {
        return apptMeetingRepo.findByMeetingUid(meetingUid)
                .orElseThrow(() -> HttpException.fromError(
                        HttpError.notFound(ms.get(MApptMgmt.meeting_access_denied_title), ms.get(MApptMgmt.meeting_not_found_detail))
                ));
    }

    private MeetingParticipantEntity getParticipantByIdAndPassword(Long meetingParticipantId, String password) {
        return meetingParticipantRepo.findByMeetingParticipantIdAndPassword(meetingParticipantId, password)
                .orElseThrow(() -> HttpException.fromError(
                        HttpError.forbidden(ms.get(MApptMgmt.meeting_access_denied_title), ms.get(MApptMgmt.meeting_invalid_participant_detail))
                ));
    }

    private MeetingParticipantEntity getParticipantByToken(String sessionToken) {
//        return meetingParticipantRepo.findBySessionToken(sessionToken)
//                .orElseThrow(() -> HttpException.fromError(
//                        HttpError.notFound(ms.get(MError.resource_not_found_title), ms.get(MError.resource_not_found_details))
//                ));
        return null;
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