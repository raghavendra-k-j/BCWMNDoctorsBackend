package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.MeetingDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.meeting.models.ZoomRoleType;
import sentia.aryamba.clinic_mgmt.modules.meeting.models.ZoomTokenReq;
import sentia.aryamba.clinic_mgmt.modules.meeting.services.ZoomTokenGenerator;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class ApptMeetingService {

    private final ApptMeetingRepo apptMeetingRepo;
    private final AppMessageSource ms;
    private final ZoomTokenGenerator zoomTokenGenerator;
    private final ApptRepo apptRepo;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;

    public MeetingDetails getMeetingDetailsByLink(@NotBlank String link) {
        ApptMeetingEntity meetingEntity = getApptMeetingByLink(link);
        ApptEntity apptEntity = apptRepo.findById(meetingEntity.getApptId()).orElseThrow();
        StaffEntity staffEntity = staffRepo.findById(apptEntity.getDoctorId()).orElseThrow();
        PatientEntity patientEntity = patientRepo.findById(apptEntity.getPatientId()).orElseThrow();

        MeetingDetails meetingDetails = new MeetingDetails();
        var zoomTokenReq = new ZoomTokenReq();
        var sessionId = meetingEntity.getApptMeetingId().toString();
        meetingDetails.setSessionId(sessionId);
        zoomTokenReq.setTpc(sessionId);
        if (meetingEntity.getHostLink().equals(link)) {
            meetingDetails.setUserName(String.format("Dr. %s %s", staffEntity.getFirstName(), staffEntity.getLastName()));
            zoomTokenReq.setRoleType(ZoomRoleType.HOST);
        } else {
            meetingDetails.setUserName(patientEntity.getName());
            zoomTokenReq.setRoleType(ZoomRoleType.PARTICIPANT);
        }
        zoomTokenReq.setExp(LocalDateTime.now().plusDays(1));
        String meetingToken = zoomTokenGenerator.generateMeetingToken(zoomTokenReq);
        meetingDetails.setSessionToken(meetingToken);

        return meetingDetails;
    }


    public ApptMeetingEntity getApptMeetingByLink(String link) {
        var optMeetingEntity = apptMeetingRepo.findFirstByHostLinkOrParticipantLink(link, link);
        if (optMeetingEntity.isEmpty()) {
            HttpError httpError = HttpError.notFound(ms.get(MError.resource_not_found_title), ms.get(MError.resource_not_found_details));
            throw HttpException.fromError(httpError);
        }
        return optMeetingEntity.get();
    }


}
