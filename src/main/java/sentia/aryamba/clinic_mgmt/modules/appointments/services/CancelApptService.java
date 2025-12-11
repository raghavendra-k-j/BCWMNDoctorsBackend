package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CancelApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActorType;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.time.LocalDateTime;


/**
 * Cancels the already booked appointment which is either in the following statuses:
 * DRAFT - Appointment is created for identification purpose
 * TENTATIVE - Appointment is created, payment link is generated but not paid yet
 * CONFIRMED - Appointment is created and paid
 * CANCELLED - Appointment is already cancelled
 * COMPLETED - Appointment is already completed
 * <p>
 */

@Service
@Slf4j
@RequiredArgsConstructor
public class CancelApptService {

    private final ApptHelper apptHelper;
    private final ApptDetailsService apptDetailsService;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final ApptRepo apptRepo;
    private final AppMessageSource ms;
    private final ApptNotificationService apptNotificationService;

    @Transactional
    public ApptDetails cancelAppt(@NotNull CurrentActor actor, @Valid CancelApptReq req) {
        // Trim all String fields
        StringTrimmer.trimAllStringsToNull(req);

        var resEither = doCancelAppt(actor, req);
        if (resEither.isError()) {
            var httpError = resEither.getError();
            throw HttpException.fromError(httpError);
        }

        // Send notification after transaction commit
        Long apptId = req.getApptId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptNotificationService.sendApptCancellationNotification(apptId);
            }
        });

        return resEither.getValue();
    }

    private ResEither<HttpError, ApptDetails> doCancelAppt(CurrentActor actor, @Valid CancelApptReq req) {
        // Fetch the appointment entity
        ApptEntity apptEntity = apptHelper.requireByIdOrThrow(req.getApptId());

        // Must not be already cancelled
        ApptStatus apptStatus = apptEntity.getStatus();
        if (apptStatus == ApptStatus.CANCELLED) {
            var httpError = HttpError.badRequest(ms.get(MApptMgmt.cancel_appt_already_cancelled_detail));
            return ResEither.error(httpError);
        }

        // Cannot cancel completed appointments
        if (apptStatus == ApptStatus.COMPLETED) {
            var httpError = HttpError.badRequest(ms.get(MApptMgmt.cancel_appt_completed_cannot_cancel_detail));
            return ResEither.error(httpError);
        }

        // Clone for Audit
        ApptEntity oldApptEntity = apptEntity.clone();

        // Update appointment status to CANCELLED
        apptEntity.setStatus(ApptStatus.CANCELLED);
        apptEntity.setCancelledAt(LocalDateTime.now());
        apptEntity.setCancellationReason(req.getReason());
        if (actor.getActorType() == CurrentActorType.STAFF) {
            apptEntity.setCancelledByStaffId(actor.getId());
        } else if (actor.getActorType() == CurrentActorType.PATIENT) {
            apptEntity.setCancelledByPatientId(actor.getId());
        } else {
            log.error("Unknown actor type for cancellation: {}", actor.getActorType());
            throw new RuntimeException("Unknown actor type for cancellation");
        }

        // Save the updated appointment entity
        apptRepo.save(apptEntity);

        // Audit Log
        auditHelperService.auditUpdates(apptEntity, oldApptEntity, actor);

        // TODO: Release the slot - to be implemented

        // Return updated appointment details
        var apptDetails = apptDetailsService.findById(apptEntity.getApptId());
        return ResEither.value(apptDetails);
    }

}
