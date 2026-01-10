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
     * Used by CreateApptService for free appointments.
     */
    public void confirmAppt(@NotNull CurrentStaff actor, @NotNull ApptEntity apptEntity, @NotNull DoctorSlotEntity slotEntity, @NotNull LocalDateTime currentTime) {
        confirmApptInternal(apptEntity, slotEntity, actor.getId());
    }

    /**
     * Marks the appointment as confirmed and creates associated meeting links.
     * Used by ApptPaymentCaptureService after payment is captured (can be triggered by patient or staff).
     *
     * @param apptEntity  The appointment to confirm
     * @param slotEntity  The slot to book
     * @param updatedById Optional staff ID who performed the action (null for patient-triggered captures)
     */
    public void confirmApptAfterPayment(@NotNull ApptEntity apptEntity, @NotNull DoctorSlotEntity slotEntity, Long updatedById) {
        confirmApptInternal(apptEntity, slotEntity, updatedById);
    }

    private void confirmApptInternal(ApptEntity apptEntity, DoctorSlotEntity slotEntity, Long updatedById) {
        // Update appointment status
        apptEntity.setStatus(ApptStatus.CONFIRMED);
        apptEntity.setHoldExpiresAt(null);
        if (updatedById != null) {
            apptEntity.setUpdatedBy(updatedById);
        }
        apptRepo.save(apptEntity);

        // Book the slot
        //TODO: Update updatedById to actor ID
        apptSlotMgmtHelper.bookSlot(slotEntity, slotEntity.getDoctorId());

        // Create meeting entity
        ApptMeetingEntity meetingEntity = createApptMeetingEntity(apptEntity);
        apptMeetingRepo.save(meetingEntity);
    }

    private ApptMeetingEntity createApptMeetingEntity(ApptEntity apptEntity) {
        ApptMeetingEntity meetingEntity = new ApptMeetingEntity();
        meetingEntity.setApptId(apptEntity.getApptId());
        meetingEntity.setDoctorLink(uidService.generateUID());
        meetingEntity.setCoHostLink(uidService.generateUID());
        meetingEntity.setPatientLink(uidService.generateUID());
        meetingEntity.setCoParticipantLink(uidService.generateUID());
        return meetingEntity;
    }

}
