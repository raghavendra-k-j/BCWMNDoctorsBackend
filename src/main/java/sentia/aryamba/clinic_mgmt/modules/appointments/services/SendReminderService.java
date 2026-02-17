package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.ApptMeetingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;

@Service
@RequiredArgsConstructor
public class SendReminderService {

    private final ApptRepo apptRepo;
    private final ApptMeetingHelper meetingHelper;
    private final AppLinkService appLinkService;

    public void sendReminder(ApptEntity apptEntity) {
        var meetingDto = meetingHelper.buildApptMeetingDtoIfOnline(apptEntity);
        var patient = meetingDto.getPatientParticipant();
        var doctor = meetingDto.getStaffParticipant();

        String patientLink = appLinkService.getAppointmentMeetingUrl(
                patient.getApptMeetingId(),
                patient.getMeetingParticipantId(),
                patient.getPassword()
        );

        String doctorLink = appLinkService.getAppointmentMeetingUrl(
                doctor.getApptMeetingId(),
                doctor.getMeetingParticipantId(),
                doctor.getPassword()
        );

    }

}
