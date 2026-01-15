package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptMeetingDto;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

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
    public void handle(@NotNull Long apptId, @NotNull ApptCreatedEventService.ApptCreatedEventDto eventDto) {
        if (ApptStatus.CONFIRMED.equals(eventDto.apptEntity.getStatus())) {
            apptNotificationSender.sendConfirmedNotification(apptId);
        } else {
            apptNotificationSender.sendCreatedNotification(apptId);
        }
    }

    /**
     * Dto record containing all entities needed for appointment creation event.
     */
    public record ApptCreatedEventDto(
            CurrentActor actor,
            StaffEntity staffEntity,
            PatientEntity patientEntity,
            DoctorSlotEntity slotEntity,
            BranchEntity branchEntity,
            FacilityEntity facilityEntity,
            ApptEntity apptEntity,
            ApptPaymentEntity apptPaymentEntity,
            ApptMeetingDto apptMeetingDto
    ) {
    }
}
