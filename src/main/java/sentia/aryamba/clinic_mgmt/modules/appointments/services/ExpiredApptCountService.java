package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ExpiredApptCountRes;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ExpiredApptReminderStatusRes;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class ExpiredApptCountService {

    private final ApptRepo apptRepo;
    private final StaffAccessService staffAccessService;
    private final ApptConfigHelper apptConfigHelper;

    public ExpiredApptCountRes getExpiredCount(@NotNull CurrentActor actor) {
        return new ExpiredApptCountRes(resolveExpiredCount(actor));
    }

    public ExpiredApptReminderStatusRes getExpiredReminderStatus(@NotNull CurrentActor actor) {
        LocalDateTime evaluatedAt = LocalDateTime.now();
        long count = resolveExpiredCount(actor);
        int reminderIntervalMinutes = apptConfigHelper.getExpiredReminderIntervalMinutes(actor.getFacilityId());

        return new ExpiredApptReminderStatusRes(count, reminderIntervalMinutes, evaluatedAt);
    }

    private long resolveExpiredCount(@NotNull CurrentActor actor) {
        if (actor.getType().isPatient()) {
            return apptRepo.countExpiredAppointmentsByFacilityIdAndPatientId(
                    actor.getFacilityId(),
                    actor.getActorId()
            );
        }

        staffAccessService.checkPermission(actor.asStaff(), Permissions.ONLINE_APPOINTMENTS_VIEW);
        if (actor.asStaff().getRoleType().isDoctor()) {
            return apptRepo.countExpiredAppointmentsByFacilityIdAndDoctorId(
                    actor.getFacilityId(),
                    actor.asStaff().getId()
            );
        }
        return apptRepo.countExpiredAppointmentsByFacilityId(actor.getFacilityId());
    }
}
