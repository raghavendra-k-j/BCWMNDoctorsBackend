package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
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
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class CancelApptService {

    private final ApptRepo apptRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final AuditHelperService auditHelperService;
    private final StaffAccessService staffAccessService;
    private final ApptSlotValidationService slotValidationService;
    private final ApptDetailsHelper apptDetailsHelper;
    private final ApptNotificationService apptNotificationService;
    private final ApptRefundService apptRefundService;
    private final ApptConfigHelper apptConfigHelper;
    private final AppMessageSource ms;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails cancelAppt(@NotNull CurrentActor actor, @NotNull Long apptId, @Valid CancelApptReq req) {
        log.debug("Cancelling appointment - apptId: {}, actor: {} ({})", apptId, actor.getId(), actor.getType());

        // Check Permission (only for Staff)
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission((CurrentStaff) actor, Permissions.ONLINE_APPOINTMENTS_CANCEL);
        }

        // Trim all String fields
        StringTrimmer.trimAllStringsToNull(req);

        // Perform cancellation logic
        var resEither = doCancelAppt(actor, apptId, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MApptMgmt.cancel_appt_failed_title), resEither.getError());
        }
        return resEither.getValue();
    }

    private ResEither<HttpError, ApptDetails> doCancelAppt(CurrentActor actor, Long apptId, CancelApptReq req) {
        // Fetch appointment by facilityId and apptId (ensures appointment belongs to same facility)
        var apptOpt = apptRepo.findByFacilityIdAndApptId(actor.getFacilityId(), apptId);
        if (apptOpt.isEmpty()) {
            log.debug("Appointment not found: {} in facility: {}", apptId, actor.getFacilityId());
            return ResEither.error(HttpError.notFound(ms.get(MApptMgmt.cancel_appt_not_found)));
        }
        ApptEntity appt = apptOpt.get();

        // Validate appointment can be cancelled (status check)
        if (!isCancellable(appt)) {
            log.debug("Appointment {} cannot be cancelled, status: {}", apptId, appt.getStatus());
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.cancel_appt_invalid_status)));
        }

        // Check if within cancellable window
        var windowCheck = checkCancellationWindow(actor, appt);
        if (windowCheck.isError()) {
            return ResEither.error(windowCheck.getError());
        }

        // Clone for Audit
        ApptEntity oldAppt = appt.clone();

        // Update appointment status to CANCELLED
        appt.setStatus(ApptStatus.CANCELLED);
        appt.setCancelledAt(LocalDateTime.now());
        appt.setCancellationReason(req.getReason());

        // Set who cancelled the appointment
        if (actor.getType().isStaff()) {
            appt.setCancelledByStaffId(actor.getId());
            appt.setUpdatedBy(actor.getId());
        } else if (actor.getType().isPatient()) {
            appt.setCancelledByPatientId(actor.getId());
        }

        // Save the updated appointment entity
        apptRepo.save(appt);
        log.debug("Appointment {} cancelled successfully", appt.getApptId());

        // Release the slot (make it available again)
        releaseSlot(appt, actor);

        // Audit Log
        auditHelperService.auditUpdates(appt, oldAppt, actor);

        // Create refund request (async - will be processed by scheduler)
        // This is done BEFORE commit so we can rollback if refund creation fails
        apptRefundService.createRefundRequest(appt.getApptId(), actor);

        // Register post-commit notification
        final Long notifyApptId = appt.getApptId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                log.debug("Transaction committed - sending cancellation notification for apptId: {}", notifyApptId);
                apptNotificationService.sendApptCancellationNotification(notifyApptId);
            }
        });

        // Build and return appointment details
        var apptDetails = apptDetailsHelper.buildApptDetails(appt);
        return ResEither.value(apptDetails);
    }

    private boolean isCancellable(ApptEntity appt) {
        // Only TENTATIVE and CONFIRMED appointments can be cancelled
        return ApptStatus.TENTATIVE.equals(appt.getStatus()) || ApptStatus.CONFIRMED.equals(appt.getStatus());
    }

    private ResEither<HttpError, Void> checkCancellationWindow(CurrentActor actor, ApptEntity appt) {
        // Get minimum lead time based on actor type
        int minLeadTimeMinutes;
        if (actor.getType().isStaff()) {
            minLeadTimeMinutes = apptConfigHelper.getStaffCancellationMinLeadTime(actor.getFacilityId());
        } else {
            minLeadTimeMinutes = apptConfigHelper.getPatientCancellationMinLeadTime(actor.getFacilityId());
        }

        if (minLeadTimeMinutes <= 0) {
            // No restriction configured
            return ResEither.value(null);
        }

        LocalDateTime apptStartTime = appt.getStartsAt();
        LocalDateTime earliestCancellationTime = apptStartTime.minusMinutes(minLeadTimeMinutes);
        LocalDateTime now = LocalDateTime.now();

        if (now.isAfter(earliestCancellationTime)) {
            log.debug("Appointment {} is outside cancellation window. Required: {} min before, Current time: {}, Appt time: {}", appt.getApptId(), minLeadTimeMinutes, now, apptStartTime);
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.cancel_appt_outside_window, minLeadTimeMinutes)));
        }

        return ResEither.value(null);
    }

    private void releaseSlot(ApptEntity appt, CurrentActor actor) {
        if (appt.getSlotId() == null) {
            log.debug("No slot associated with appointment {}", appt.getApptId());
            return;
        }

        DoctorSlotEntity slot = doctorSlotRepo.findById(appt.getSlotId()).orElse(null);
        if (slot == null) {
            log.debug("Slot {} not found for appointment {}", appt.getSlotId(), appt.getApptId());
            return;
        }

        // Release the slot
        Long staffId = actor.getType().isStaff() ? actor.getId() : null;
        slotValidationService.releaseSlot(slot, staffId);
        log.debug("Released slot {} for cancelled appointment {}", slot.getSlotId(), appt.getApptId());
    }
}
