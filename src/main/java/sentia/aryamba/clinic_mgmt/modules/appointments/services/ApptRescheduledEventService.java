package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

import java.util.List;

/**
 * Handles post-commit tasks for rescheduled appointments.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ApptRescheduledEventService {

    private final ApptNotificationSender apptNotificationSender;

    /**
     * Handles appointment rescheduled event with detailed logging and notification sending.
     */
    public void handle(@NotNull Long apptId, @NotNull ApptRescheduledEventContext context) {
        log.info("Appointment rescheduled event triggered for appointment ID: {}, " +
                        "Facility ID: {}, Branch ID: {}, Patient ID: {}, " +
                        "Old Doctor: {}, New Doctor: {}, " +
                        "Old Time: {} - {}, New Time: {} - {}, " +
                        "Rescheduled By: {} ({})",
                apptId,
                context.facility().getFacilityId(),
                context.branch() != null ? context.branch().getBranchId() : "N/A",
                context.patient().getPatientId(),
                context.oldStaff().getStaffId(),
                context.newStaff().getStaffId(),
                context.oldSlot().getStartsAt(),
                context.oldSlot().getEndsAt(),
                context.newSlot().getStartsAt(),
                context.newSlot().getEndsAt(),
                context.actor().getId(),
                context.actor().getType()
        );

        // Send reschedule notification
        apptNotificationSender.sendRescheduledNotification(apptId);
    }

    /**
     * Context record containing all entities needed for appointment reschedule event.
     */
    public record ApptRescheduledEventContext(
            CurrentActor actor,
            DoctorSlotEntity oldSlot,
            DoctorSlotEntity newSlot,
            StaffEntity oldStaff,
            StaffEntity newStaff,
            PatientEntity patient,
            BranchEntity branch,
            FacilityEntity facility,
            ApptMeetingEntity meeting,
            List<MeetingParticipantEntity> participants
    ) {
    }
}
