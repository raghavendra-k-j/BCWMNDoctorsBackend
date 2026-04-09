package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.CompleteNotAllowedInThisStatusException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.KeyParticipantsNotJoinedException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.VisitAlreadyLinkedException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.VisitNotExistsException;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptDetailsService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

/**
 * Service for marking an appointment as completed.
 * Handles permission checks and delegates business logic to CompleteApptApi.
 * Code Review: COMPLETED
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ApptCompleteService {

    private final AppMessageSource ms;
    private final StaffAccessService staffAccessService;
    private final ApptRepo apptRepo;
    private final ApptDetailsService apptDetailsService;
    private final CompleteApptApi completeApptApi;

    /**
     * Marks the appointment as completed.
     * Code Review: COMPLETED
     */
    @Transactional
    public ApptDetails completeAppt(@NotNull CurrentStaff actor, @NotNull Long apptId) {
        // If any other staff member tries to complete the appointment, they must have the permission.
        // For doctors, they can complete the appointment without the permission as long as they are linked to the appointment.
        boolean existsByDoctorIdAndApptId = apptRepo.existsByApptIdAndDoctorId(apptId, Long.parseLong(actor.getActorId()));
        if (!existsByDoctorIdAndApptId) {
            staffAccessService.checkPermission(actor, Permissions.ONLINE_APPOINTMENTS_COMPLETE);
        }

        // Perform the completion(API will handle everything)
        try {
            completeApptApi.completeInExistingTxn(
                    apptId,
                    actor.getFacilityId(),
                    actor.getType(),
                    actor.getActorId(),
                    ms.get(MApptMgmt.complete_appt_failed_title),
                    null,
                    null,
                    null);
            return apptDetailsService.getApptDetailsById(actor, apptId);
        } catch (CompleteNotAllowedInThisStatusException e) {
            String detail = ApptStatus.COMPLETED.equals(e.getApptStatus())
                    ? ms.get(MApptMgmt.complete_appt_status_already_completed_detail)
                    : ms.get(MApptMgmt.complete_appt_status_not_confirmed_detail);
            throw failComplete(HttpError.badRequest(detail));
        } catch (VisitNotExistsException e) {
            HttpError error = HttpError.badRequest(ms.get(MApptMgmt.complete_appt_visit_not_found_detail));
            throw failComplete(error);
        } catch (VisitAlreadyLinkedException ex) {
            HttpError error = HttpError.conflict(ms.get(MApptMgmt.complete_appt_visit_already_linked_detail));
            throw failComplete(error);
        } catch (KeyParticipantsNotJoinedException e) {
            HttpError error = HttpError.badRequest(e.getMessage());
            throw failComplete(error);
        }
    }

    /**
     * Code Review: COMPLETED
     */
    private HttpException failComplete(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.complete_appt_failed_title), error);
    }
}
