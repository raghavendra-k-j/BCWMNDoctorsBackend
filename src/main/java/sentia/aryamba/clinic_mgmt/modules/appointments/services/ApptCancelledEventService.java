package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRefundEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

import java.util.List;

/**
 * Handles post-commit tasks for cancelled appointments with comprehensive context.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ApptCancelledEventService {

    private final ApptNotificationSender apptNotificationSender;

    /**
     * Handles appointment cancelled event with full context for notifications and logging.
     */
    public void handle(@NotNull Long apptId, @NotNull ApptCancelledEventContext context) {
        log.info("Appointment cancelled event triggered for appointment ID: {}, " +
                "Facility ID: {}, Branch ID: {}, Patient ID: {}, Doctor ID: {}, " +
                "Cancelled By: {} ({}), Refund: {}",
                apptId,
                context.facility().getFacilityId(),
                context.branch() != null ? context.branch().getBranchId() : "N/A",
                context.patient().getPatientId(),
                context.staff().getStaffId(),
                context.actor().getId(),
                context.actor().getType(),
                context.refund() != null ? "Created (" + context.refund().getRefundAmount() + ")" : "None"
        );

        // Send cancellation notification
        apptNotificationSender.sendCancelledNotification(apptId);
    }

    /**
     * Context containing all entities and data for cancelled appointment events.
     */
    public record ApptCancelledEventContext(
            CurrentActor actor,
            StaffEntity staff,
            PatientEntity patient,
            DoctorSlotEntity slot,
            FacilityEntity facility,
            BranchEntity branch,
            ApptMeetingEntity meeting,
            List<MeetingParticipantEntity> participants,
            ApptRefundEntity refund
    ) {}
}
