package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ApptConfirmationHelper {

    private final ApptRepo apptRepo;
    private final ApptMeetingRepo apptMeetingRepo;
    private final UIDService uidService;
    private final ApptSlotMgmtHelper apptSlotMgmtHelper;

    /**
     * Marks the appointment as confirmed and creates associated meeting links.
     */
    public void confirmAppt(@NotNull CurrentStaff actor, @NotNull ApptEntity apptEntity, @NotNull DoctorSlotEntity slotEntity, @NotNull LocalDateTime currentTime) {
        // Update appointment status
        apptEntity.setStatus(ApptStatus.CONFIRMED);
        apptEntity.setHoldExpiresAt(null);
        apptRepo.save(apptEntity);

        // Book the slot
        apptSlotMgmtHelper.bookSlot(slotEntity, actor.getId());

        // Create meeting entity
        ApptMeetingEntity meetingEntity = createApptMeetingEntity(actor, apptEntity, currentTime);
        apptMeetingRepo.save(meetingEntity);
    }

    private ApptMeetingEntity createApptMeetingEntity(CurrentStaff actor, ApptEntity apptEntity, LocalDateTime now) {
        ApptMeetingEntity meetingEntity = new ApptMeetingEntity();
        meetingEntity.setApptId(apptEntity.getApptId());
        meetingEntity.setDoctorLink(uidService.generateUID());
        meetingEntity.setCoHostLink(uidService.generateUID());
        meetingEntity.setPatientLink(uidService.generateUID());
        meetingEntity.setCoParticipantLink(uidService.generateUID());
        return meetingEntity;
    }

}
