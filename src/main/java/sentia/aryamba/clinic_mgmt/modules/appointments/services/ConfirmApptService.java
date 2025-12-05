package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

@Service
@RequiredArgsConstructor
public class ConfirmApptService {

    private final ApptMeetingRepo apptMeetingRepo;
    private final ApptRepo apptRepo;
    private final ApptHelper apptHelper;
    private final UIDService uidService;
    private final ApptDetailsService apptDetailsService;

    @Transactional
    public ApptDetails confirmAppt(CurrentStaff actor, Long apptId) {
        // Fetch the Appointment Entity
        ApptEntity apptEntity = apptHelper.requiredById(apptId);

        // Create ApptMeetingEntity
        ApptMeetingEntity apptMeetingEntity = createApptMeeting(apptEntity);

        // Update apptEntity

        apptEntity.setStatus(ApptStatus.CONFIRMED);
        apptRepo.save(apptEntity);
        return apptDetailsService.getApptDetailsById(actor, apptId);
    }


    // Creates the appointment meeting entity and saves it to the repository
    private ApptMeetingEntity createApptMeeting(ApptEntity apptEntity) {
        var meetingEntity = new ApptMeetingEntity();
        meetingEntity.setApptId(apptEntity.getApptId());
        meetingEntity.setDoctorLink(uidService.generateUID());
        meetingEntity.setCoHostLink(uidService.generateUID());
        meetingEntity.setPatientLink(uidService.generateUID());
        meetingEntity.setCoParticipantLink(uidService.generateUID());
        apptMeetingRepo.save(meetingEntity);
        return meetingEntity;
    }

}
