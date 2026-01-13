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
 * Handles post-commit tasks for newly created appointments.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ApptCreatedEventService {

    private final ApptNotificationSender apptNotificationSender;

    /**
     * Handles appointment created event with detailed logging and notification sending.
     */
    public void handle(@NotNull Long apptId, @NotNull ApptCreatedEventContext context, boolean isConfirmed) {
        log.info("Appointment created event triggered for appointment ID: {}, Facility ID: {}, Branch ID: {}, Patient ID: {}, Doctor ID: {}, Created By: {} ({})",
                apptId,
                context.facility().getFacilityId(),
                context.branch() != null ? context.branch().getBranchId() : "N/A",
                context.patient().getPatientId(),
                context.staff().getStaffId(),
                context.actor().getId(),
                context.actor().getType()
        );

        // Send appropriate notification based on confirmation status
        if (isConfirmed) {
            apptNotificationSender.sendConfirmedNotification(apptId);
        } else {
            apptNotificationSender.sendCreatedNotification(apptId);
        }
    }

    /**
     * Context record containing all entities needed for appointment creation event.
     */
    public record ApptCreatedEventContext(
            CurrentActor actor,
            StaffEntity staff,
            PatientEntity patient,
            DoctorSlotEntity slot,
            BranchEntity branch,
            FacilityEntity facility,
            ApptMeetingEntity meeting,
            List<MeetingParticipantEntity> participants
    ) {
    }
}
