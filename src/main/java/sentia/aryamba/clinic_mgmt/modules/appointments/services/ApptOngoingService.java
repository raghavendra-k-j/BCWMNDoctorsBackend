package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Service for getting ongoing appointment details.
 */
@RequiredArgsConstructor
@Service
@Validated
public class ApptOngoingService {

    private final ApptRepo apptRepo;
    private final ApptDtoBuilder apptDtoBuilder;

    /**
     * Gets the currently ongoing appointment for the given actor (doctor or patient).
     * Returns null if no ongoing appointment is found.
     * Code Review: COMPLETED
     */
    public ApptDetails getOngoingAppointment(@NotNull CurrentActor actor) {
        List<ApptEntity> ongoingAppointments;
        
        if (actor.getType() == UserType.PATIENT) {
            String patientId = actor.getActorId();
            ongoingAppointments = apptRepo.findOngoingAppointmentsForPatient(patientId, LocalDateTime.now());
        } else {
            Long doctorId = Long.parseLong(actor.getActorId());
            ongoingAppointments = apptRepo.findOngoingAppointments(doctorId, LocalDateTime.now());
        }
        if (ongoingAppointments.isEmpty()) {
            return null;
        }
        return apptDtoBuilder.buildApptDetails(ongoingAppointments.get(0), actor);
    }
}
