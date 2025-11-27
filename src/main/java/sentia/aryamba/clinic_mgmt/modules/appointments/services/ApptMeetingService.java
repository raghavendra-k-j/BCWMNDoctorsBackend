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
import sentia.aryamba.clinic_mgmt.modules.appointments.models.MeetingDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.meeting.models.ZoomRoleType;
import sentia.aryamba.clinic_mgmt.modules.meeting.models.ZoomTokenReq;
import sentia.aryamba.clinic_mgmt.modules.meeting.services.ZoomTokenGenerator;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class ApptMeetingService {

    private final ApptMeetingRepo apptMeetingRepo;
    private final AppMessageSource ms;
    private final ZoomTokenGenerator zoomTokenGenerator;

    public MeetingDetails getMeetingDetailsByLink(@NotBlank String link) {
        ApptMeetingEntity meetingEntity = getApptMeetingByLink(link);

        MeetingDetails meetingDetails = new MeetingDetails();
        var zoomTokenReq = new ZoomTokenReq();
        var sessionId = meetingEntity.getApptMeetingId().toString();
        meetingDetails.setSessionId(sessionId);
        zoomTokenReq.setTpc(sessionId);
        if (meetingEntity.getHostLink().equals(link)) {
            meetingDetails.setUserName("Host");
            zoomTokenReq.setRoleType(ZoomRoleType.HOST);
        } else {
            meetingDetails.setUserName("Participant");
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
