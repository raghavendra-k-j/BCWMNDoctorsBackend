package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ApptConfirmationHelper {

    private final ApptRepo apptRepo;
    private final ApptMeetingRepo apptMeetingRepo;
    private final MeetingParticipantRepo meetingParticipantRepo;
    private final UIDService uidService;
    private final ApptSlotMgmtHelper apptSlotMgmtHelper;

    /**
     * Marks the appointment as confirmed and creates associated meeting with participants.
     * Used by CreateApptService for free appointments.
     */
    public void confirmAppt(@NotNull CurrentStaff actor, @NotNull ApptEntity apptEntity, @NotNull DoctorSlotEntity slotEntity, @NotNull LocalDateTime currentTime) {
        confirmApptInternal(apptEntity, slotEntity, actor.getId());
    }

    /**
     * Marks the appointment as confirmed and creates associated meeting with participants.
     * Used by ApptPaymentCaptureService after payment is captured (can be triggered by patient or staff).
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
        apptSlotMgmtHelper.bookSlot(slotEntity, slotEntity.getDoctorId());

        // Create meeting and participants
        ApptMeetingEntity meetingEntity = createApptMeeting(apptEntity);
        createMeetingParticipants(meetingEntity, apptEntity);
    }

    private ApptMeetingEntity createApptMeeting(ApptEntity apptEntity) {
        ApptMeetingEntity meetingEntity = new ApptMeetingEntity();
        meetingEntity.setMeetingUid(uidService.generateUID());
        meetingEntity.setApptId(apptEntity.getApptId());
        return apptMeetingRepo.save(meetingEntity);
    }

    private void createMeetingParticipants(ApptMeetingEntity meetingEntity, ApptEntity apptEntity) {
        // Create doctor participant
        MeetingParticipantEntity doctorParticipant = MeetingParticipantEntity.builder()
                .meetingParticipantId(uidService.generateUID())
                .meetingId(meetingEntity.getApptMeetingId())
                .staffId(apptEntity.getDoctorId())
                .patientId(null)
                .sessionToken(uidService.generateUID())
                .build();
        meetingParticipantRepo.save(doctorParticipant);

        // Create patient participant
        MeetingParticipantEntity patientParticipant = MeetingParticipantEntity.builder()
                .meetingParticipantId(uidService.generateUID())
                .meetingId(meetingEntity.getApptMeetingId())
                .staffId(null)
                .patientId(apptEntity.getPatientId())
                .sessionToken(uidService.generateUID())
                .build();
        meetingParticipantRepo.save(patientParticipant);
    }
}

