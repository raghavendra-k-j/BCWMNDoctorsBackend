package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.meeting.models.ZoomRoleType;
import sentia.aryamba.clinic_mgmt.modules.meeting.models.ZoomTokenReq;
import sentia.aryamba.clinic_mgmt.modules.meeting.services.ZoomTokenGenerator;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Validated
public class ApptMeetingService {

    private final ApptMeetingRepo apptMeetingRepo;
    private final AppMessageSource ms;
    private final ZoomTokenGenerator zoomTokenGenerator;
    private final ApptRepo apptRepo;
    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final PatientRepo patientRepo;
    private final DoctorSlotRepo doctorSlotRepo;

    //#region Meeting Details
    public MeetingDetails getMeetingDetailsByLink(@NotBlank String link) {
        // Fetch specific meeting and related appointment data
        var meeting = getApptMeetingByLink(link);
        var appt = apptRepo.findById(meeting.getApptId()).orElseThrow();
        var slot = doctorSlotRepo.findById(appt.getSlotId()).orElseThrow();

        // Fetch participants data
        var staff = staffRepo.findById(appt.getDoctorId()).orElseThrow();
        var doctor = doctorRepo.findById(appt.getDoctorId()).orElseThrow();
        var patient = patientRepo.findById(appt.getPatientId()).orElseThrow();

        // Build and populate the response object
        var details = new MeetingDetails();
        details.setApptId(appt.getApptId());
        details.setApptStatus(appt.getStatus());
        details.setSessionId(getMeetingSessionId(meeting));
        var attendeeRole = getMeetingLinkType(meeting, link);
        details.setAttendeeRole(attendeeRole);
        if (attendeeRole == AttendeeRole.CO_HOST || attendeeRole == AttendeeRole.CO_PARTICIPANT) {
            details.setGuestUserId(UUID.randomUUID().toString());
        }

        details.setDoctorInfo(mapToDoctorInfo(staff, doctor));
        details.setPatientInfo(mapToPatientInfo(patient));

        // Set timing details
        details.setStartsAt(slot.getStartsAt());
        details.setEndsAt(slot.getEndsAt());
        details.setDurationInMinutes(slot.getDurationInMinutes());

        return details;
    }
    //#endregion


    //#region Meeting Token Generation
    public MeetingToken generateMeetingToken(@NotBlank String link, String guestUserId) {
        var meeting = getApptMeetingByLink(link);
        var role = link.equals(meeting.getDoctorLink()) ? ZoomRoleType.HOST : ZoomRoleType.PARTICIPANT;

        var appt = apptRepo.findById(meeting.getApptId()).orElseThrow();


        // Prepare the token request
        var req = new ZoomTokenReq();
        req.setSessionId(getMeetingSessionId(meeting));
        req.setRoleType(role);
        // TODO: Update expiration logic via configs
        req.setExp(LocalDateTime.now().plusDays(1));

        if (link.equals(meeting.getDoctorLink())) {
            req.setUserIdentity(String.valueOf(appt.getDoctorId()));
        } else if (link.equals(meeting.getPatientLink())) {
            req.setUserIdentity(String.valueOf(appt.getPatientId()));
        } else {
            if (guestUserId == null || guestUserId.isBlank()) {
                throw new IllegalArgumentException("Guest User ID is required for guest links");
            }
            req.setUserIdentity(guestUserId);
        }

        return new MeetingToken(req.getSessionId(), zoomTokenGenerator.generateMeetingToken(req));
    }
    //#endregion


    //#region Helpers
    private AttendeeRole getMeetingLinkType(ApptMeetingEntity meeting, String link) {
        if (link.equals(meeting.getDoctorLink())) {
            return AttendeeRole.DOCTOR;
        } else if (link.equals(meeting.getPatientLink())) {
            return AttendeeRole.PATIENT;
        } else if (link.equals(meeting.getCoHostLink())) {
            return AttendeeRole.CO_HOST;
        } else if (link.equals(meeting.getCoParticipantLink())) {
            return AttendeeRole.CO_PARTICIPANT;
        } else {
            throw HttpException.fromError(
                    HttpError.notFound(ms.get(MError.resource_not_found_title), ms.get(MError.resource_not_found_details))
            );
        }
    }

    private ApptMeetingEntity getApptMeetingByLink(String link) {
        return apptMeetingRepo.findByLink(link)
                .orElseThrow(() -> HttpException.fromError(
                        HttpError.notFound(ms.get(MError.resource_not_found_title), ms.get(MError.resource_not_found_details))
                ));
    }

    private String getMeetingSessionId(ApptMeetingEntity apptMeetingEntity) {
        return apptMeetingEntity.getApptMeetingId().toString();
    }
    //#endregion


    //#region DTO Mappers
    private MeetingDoctorInfo mapToDoctorInfo(StaffEntity staff, DoctorEntity doctor) {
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

    private MeetingPatientInfo mapToPatientInfo(PatientEntity patient) {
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