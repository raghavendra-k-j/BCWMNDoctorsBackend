package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.CancelApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * API for cancelling the appointment
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class CancelApptService {

    private final AppMessageSource ms;
    private final ApptHelper apptHelper;
    private final StaffAccessService staffAccessService;
    private final ApptRepo apptRepo;
    private final AuditHelperService auditHelperService;

    public ApptDetails cancel(@NotNull CurrentActor actor, @NotNull @Valid CancelApptReq req) {
        // Check permissions and lock appointment
        checkCancellationPermission(actor, req);

        LocalDateTime now = LocalDateTime.now();

        // Lock appointment lifecycle for cancellation
        apptHelper.lockApptLifecycle(req.getApptId());

        // Fetch appointment and payment entities
        ApptEntity appt = apptHelper.fetchAndAssertApptByFacilityIdAndApptId(
                actor.getFacilityId(), req.getApptId(), ms.get(MApptMgmt.cancel_appt_failed_title));
        ApptPaymentEntity apptPayment = null;
        if (Boolean.TRUE.equals(appt.getIsFreeAppointment())) {
            apptPayment = apptHelper.fetchAndAssertApptPaymentByApptId(
                    req.getApptId(), ms.get(MApptMgmt.cancel_appt_failed_title));
        }

        ApptStatus apptStatus = appt.getStatus();

        // Check if appointment status allows cancellation
        validateApptStatus(apptStatus);
        return null;
    }

    /**
     * Validate if the appointment status allows cancellation
     * Code Review: COMPLETED
     */
    private void validateApptStatus(ApptStatus apptStatus) {
        // Only tentative and confirmed appointments can be cancelled
        if (ApptStatus.TENTATIVE.equals(apptStatus) || ApptStatus.CONFIRMED.equals(apptStatus)) {
            return;
        }
        throw failCancel(HttpError.conflict(ms.get(MApptMgmt.cancel_appt_invalid_status_detail)));
    }

    /**
     * Check if the actor has permission to cancel the appointment
     * Code Review: COMPLETED
     */
    private void checkCancellationPermission(@NotNull CurrentActor actor, @NotNull @Valid CancelApptReq req) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), Permissions.ONLINE_APPOINTMENTS_CANCEL);
        } else if (actor.getType().isPatient()) {
            boolean exists = apptRepo.existsByApptIdAndPatientId(req.getApptId(), actor.getActorId());
            if (!exists) {
                throw failCancel(HttpError.notFound(ms.get(MApptMgmt.common_appt_not_found_detail)));
            }
        }
        throw new IllegalStateException("Unsupported actor type: " + actor.getType());
    }


    private ApptDetails handleTentativeApptCancellation(
            ApptEntity appt, CancelApptReq req,
            LocalDateTime now, UserType type, String actorId
    ) {
        updateApptToCancelled(appt, now, type, actorId);
//        createCancellationEntity(appt);
        return null;
    }


    private ApptDetails handleConfirmedApptCancellation(ApptEntity appt, ApptPaymentEntity apptPayment, CancelApptReq req) {
        return null;
    }


    /**
     * Updates the appointment status to CANCELLED and audits the change
     * Code Review: COMPLETED
     */
    private void updateApptToCancelled(ApptEntity appt, LocalDateTime now, UserType actorType, String actorId) {
        // Clone for Audit
        ApptEntity oldAppt = appt.clone();

        // Update Fields
        appt.setStatus(ApptStatus.CANCELLED);
        appt.setUpdatedAt(now);
        appt.setUpdatedByUserType(actorType);
        appt.setUpdatedBy(actorId);

        // Save
        apptRepo.save(appt);

        // Audit
        auditHelperService.auditUpdates(appt, oldAppt, actorType, actorId);
    }


    /*
     * apptCancellationId, apptId,
     * cancellationReason, cancelledAt,
     * isSystemInitiated,
     * cancelledBy, cancelledByUserType,
     * refundTier, refundPercentage, refundAmount, refundStatus, ineligibleReason, refundMode,
     * createdAt, createdBy, createdByUserType,
     * updatedAt, updatedBy, updatedByUserType, version
     * */
    private void createCancellationEntity(
            ApptEntity appt,
            String cancellationReason,
            LocalDateTime now,
            Boolean isSystemInitiated,
            UserType cancelledByUserType, String cancelledBy,
            RefundTier refundTier, Integer refundPercentage, BigDecimal refundAmount,
            CancellationRefundStatus refundStatus, RefundIneligibleReason ineligibleReason
    ) {
        var cancellationEntity = new ApptCancellationEntity();
        cancellationEntity.setApptId(appt.getApptId());
        cancellationEntity.setCancellationReason(cancellationReason);
        cancellationEntity.setCancelledAt(now);
        cancellationEntity.setIsSystemInitiated(isSystemInitiated);
        cancellationEntity.setCancelledBy(cancelledBy);
        cancellationEntity.setCancelledByUserType(cancelledByUserType);

    }


    /**
     * Helper to create and throw HttpException for cancellation failure
     * Code Review: COMPLETED
     */
    private HttpException failCancel(HttpError error) {
        String title = ms.get(MApptMgmt.cancel_appt_failed_title);
        return HttpException.fromError(title, error);
    }

}
