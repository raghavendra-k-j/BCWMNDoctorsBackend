package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CancelApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CancellationContext;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Service for handling appointment cancellation for both staff and patients.
 *
 * <h2>Features</h2>
 * <ul>
 *   <li>Supports cancellation by both <b>staff</b> and <b>patients</b></li>
 *   <li>Configurable cancellation lead time windows per actor type</li>
 *   <li>Automatic refund calculation based on cancellation timing</li>
 *   <li>Staff can customize refund amount or waive processing fees</li>
 *   <li>Releases booked slot back to available pool</li>
 *   <li>Triggers post-commit events for notifications</li>
 * </ul>
 *
 * <h2>Actors</h2>
 * <ul>
 *   <li><b>Staff:</b> Requires {@code ONLINE_APPOINTMENTS_CANCEL} permission. Can cancel any appointment in their facility.</li>
 *   <li><b>Patient:</b> Can only cancel their own appointments. No permission check required.</li>
 * </ul>
 *
 * <h2>Cancellation Window</h2>
 * <p>Configured via:</p>
 * <ul>
 *   <li>{@code appointments.staff-cancel-min-lead-time-minutes} - Lead time for staff (default: 0)</li>
 *   <li>{@code appointments.patient-cancel-min-lead-time-minutes} - Lead time for patients (default: 120)</li>
 * </ul>
 *
 * <h2>Refund Logic</h2>
 * <pre>
 * Full Refund Window: appointments.full-refund-window-minutes (default: 1440 / 24h)
 * Processing Fee: appointments.refund-processing-fee (default: 0)
 * Partial Refund %: appointments.partial-refund-percentage (default: 50%)
 *
 * If cancelled BEFORE fullRefundCutoff:
 *     refundAmount = paymentAmount × 100% - processingFee
 * If cancelled AFTER fullRefundCutoff:
 *     refundAmount = paymentAmount × partialRefundPercentage% - processingFee
 *
 * Staff Options:
 *     - customRefundAmount: Override computed amount (if staff-can-edit-refund = true)
 *     - waiveProcessingFee: Skip processing fee deduction (for hospital mistakes)
 * </pre>
 *
 * <h2>Workflow</h2>
 * <ol>
 *   <li>Call {@link #getCancellationContext} to get eligibility and refund preview</li>
 *   <li>Display cancellation modal with computed values</li>
 *   <li>Call {@link #cancelAppt} to perform the cancellation</li>
 * </ol>
 *
 * @see CancellationContext
 * @see ApptRefundService
 */
@Service
@RequiredArgsConstructor
@Validated
public class CancelApptService {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final StaffAccessService staffAccessService;
    private final ApptSlotMgmtHelper apptSlotMgmtHelper;
    private final ApptDetailsHelper apptDetailsHelper;
    private final ApptConfigHelper apptConfigHelper;
    private final ApptRefundService apptRefundService;
    private final ApptCancellationHelper apptCancellationHelper;
    private final AppMessageSource ms;

    // #region Cancellation Context

    /**
     * Returns cancellation context for UI display.
     * Includes eligibility, refund details, and window information.
     */
    public CancellationContext getCancellationContext(@NotNull CurrentActor actor, @NotNull Long apptId) {
        CancellationContext ctx = new CancellationContext();
        LocalDateTime now = LocalDateTime.now();
        Long facilityId = actor.getFacilityId();

        // Set computation timestamp
        ctx.setComputedAt(now);
        ctx.setApptId(apptId);

        // Fetch appointment
        ApptEntity appt = apptRepo.findByFacilityIdAndApptId(facilityId, apptId).orElse(null);
        if (appt == null) {
            ctx.setCanCancel(false);
            ctx.setCannotCancelReason(ms.get(MApptMgmt.cancel_appt_not_found_detail));
            return ctx;
        }

        ctx.setAppointmentStartTime(appt.getStartsAt());
        ctx.setAppointmentStatus(appt.getStatus() != null ? appt.getStatus().getValue() : null);

        // Patient ownership check
        if (actor.getType().isPatient() && !actor.getId().equals(appt.getPatientId())) {
            ctx.setCanCancel(false);
            ctx.setCannotCancelReason(ms.get(MApptMgmt.cancel_appt_not_own_appointment_detail));
            return ctx;
        }

        // Status check
        if (!ApptStatus.TENTATIVE.equals(appt.getStatus()) && !ApptStatus.CONFIRMED.equals(appt.getStatus())) {
            ctx.setCanCancel(false);
            ctx.setCannotCancelReason(ms.get(MApptMgmt.cancel_appt_invalid_status_detail));
            return ctx;
        }

        // Cancellation lead time
        int minLeadTimeMinutes = actor.getType().isStaff()
                ? apptConfigHelper.getStaffCancellationMinLeadTimeMinutes(facilityId)
                : apptConfigHelper.getPatientCancellationMinLeadTimeMinutes(facilityId);
        ctx.setCancellationLeadTimeMinutes(minLeadTimeMinutes);

        // Cancellation deadline
        LocalDateTime cancellationDeadline = minLeadTimeMinutes > 0
                ? appt.getStartsAt().minusMinutes(minLeadTimeMinutes)
                : null;
        ctx.setCancellationDeadline(cancellationDeadline);

        // Check if within cancellation window
        if (cancellationDeadline != null && now.isAfter(cancellationDeadline)) {
            ctx.setCanCancel(false);
            ctx.setCannotCancelReason(ms.get(MApptMgmt.cancel_appt_outside_window_detail, minLeadTimeMinutes));
            return ctx;
        }

        // Appointment can be cancelled
        ctx.setCanCancel(true);

        // Refund window information
        int fullRefundWindowMinutes = apptConfigHelper.getFullRefundWindowMinutes(facilityId);
        LocalDateTime fullRefundCutoff = appt.getStartsAt().minusMinutes(fullRefundWindowMinutes);
        boolean isWithinFullRefundWindow = now.isBefore(fullRefundCutoff);
        long minutesUntilAppt = ChronoUnit.MINUTES.between(now, appt.getStartsAt());

        ctx.setFullRefundWindowMinutes(fullRefundWindowMinutes);
        ctx.setFullRefundCutoff(fullRefundCutoff);
        ctx.setWithinFullRefundWindow(isWithinFullRefundWindow);
        ctx.setMinutesUntilAppointment((int) Math.max(0, minutesUntilAppt));

        // Free appointment check
        ctx.setFreeAppointment(Boolean.TRUE.equals(appt.getIsFreeAppointment()));
        if (ctx.isFreeAppointment() || appt.getPaymentId() == null) {
            ctx.setHasPayment(false);
            return ctx;
        }

        // Payment check
        ApptPaymentEntity payment = apptPaymentRepo.findById(appt.getPaymentId()).orElse(null);
        if (payment == null || !ApptPaymentStatus.SUCCESS.equals(payment.getStatus())) {
            ctx.setHasPayment(false);
            return ctx;
        }

        ctx.setHasPayment(true);
        ctx.setPaymentAmount(payment.getTotalAmount());

        // Compute refund details
        computeRefundDetails(ctx, payment.getTotalAmount(), isWithinFullRefundWindow, facilityId);

        // Staff options
        ctx.setStaffCanEditRefund(apptConfigHelper.isStaffCanEditRefund(facilityId));
        ctx.setStaffCanWaiveProcessingFee(true);

        return ctx;
    }

    private void computeRefundDetails(CancellationContext ctx, BigDecimal paymentAmount, boolean isFullRefund, Long facilityId) {
        int percentage = isFullRefund ? 100 : apptConfigHelper.getPartialRefundPercentage(facilityId);
        BigDecimal processingFee = apptConfigHelper.getRefundProcessingFee(facilityId);

        BigDecimal baseRefund = paymentAmount
                .multiply(BigDecimal.valueOf(percentage))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        BigDecimal finalRefund = baseRefund.subtract(processingFee).max(BigDecimal.ZERO);

        ctx.setRefundPercentage(percentage);
        ctx.setBaseRefundAmount(baseRefund);
        ctx.setProcessingFee(processingFee);
        ctx.setFinalRefundAmount(finalRefund);
        ctx.setRefundApplicable(finalRefund.compareTo(BigDecimal.ZERO) > 0);
    }

    // #endregion

    // #region Cancel Appointment

    /**
     * Cancels an appointment. Can be called by staff or patient.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails cancelAppt(@NotNull CurrentActor actor, @NotNull Long apptId, @Valid CancelApptReq req) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission((CurrentStaff) actor, Permissions.ONLINE_APPOINTMENTS_CANCEL);
        }

        StringTrimmer.trimAllStringsToNull(req);

        var resEither = doCancelAppt(actor, apptId, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MApptMgmt.cancel_appt_failed_title), resEither.getError());
        }
        return resEither.getValue();
    }

    private ResEither<HttpError, ApptDetails> doCancelAppt(CurrentActor actor, Long apptId, CancelApptReq req) {
        LocalDateTime now = LocalDateTime.now();

        var apptEntity = apptRepo.findByFacilityIdAndApptId(actor.getFacilityId(), apptId).orElse(null);
        if (apptEntity == null) {
            return ResEither.error(HttpError.notFound(ms.get(MApptMgmt.cancel_appt_not_found_detail)));
        }

        // Patient can only cancel own appointment
        if (actor.getType().isPatient() && !actor.getId().equals(apptEntity.getPatientId())) {
            return ResEither.error(HttpError.forbidden(ms.get(MApptMgmt.cancel_appt_not_own_appointment_detail)));
        }

        // Status validation
        HttpError statusError = validateCancellableStatus(apptEntity);
        if (statusError != null) {
            return ResEither.error(statusError);
        }

        // Window validation
        HttpError windowError = checkCancellationWindow(actor, apptEntity, now);
        if (windowError != null) {
            return ResEither.error(windowError);
        }

        // Update appointment
        apptEntity.setStatus(ApptStatus.CANCELLED);
        apptEntity.setCancelledAt(now);
        apptEntity.setCancellationReason(req.getReason());
        apptEntity.setHoldExpiresAt(null);

        if (actor.getType().isStaff()) {
            apptEntity.setCancelledByStaffId(actor.getId());
            apptEntity.setUpdatedBy(actor.getId());
        } else if (actor.getType().isPatient()) {
            apptEntity.setCancelledByPatientId(actor.getId());
        }

        apptRepo.save(apptEntity);

        // Release slot
        releaseSlot(apptEntity, actor);

        // Create refund
        BigDecimal customAmount = actor.getType().isStaff() ? req.getCustomRefundAmount() : null;
        boolean waiveProcessingFee = actor.getType().isStaff() && Boolean.TRUE.equals(req.getWaiveProcessingFee());
        apptRefundService.createRefundRequest(apptEntity.getApptId(), actor, customAmount, waiveProcessingFee);

        // Post-commit event for notifications
        apptCancellationHelper.registerCancellationEvent(apptEntity.getApptId());

        return ResEither.value(apptDetailsHelper.buildApptDetails(apptEntity));
    }

    // #endregion

    // #region Validation Helpers

    private HttpError validateCancellableStatus(ApptEntity apptEntity) {
        if (ApptStatus.TENTATIVE.equals(apptEntity.getStatus()) || ApptStatus.CONFIRMED.equals(apptEntity.getStatus())) {
            return null;
        }
        return HttpError.badRequest(ms.get(MApptMgmt.cancel_appt_invalid_status_detail));
    }

    private HttpError checkCancellationWindow(CurrentActor actor, ApptEntity appt, LocalDateTime now) {
        int minLeadTimeMinutes = actor.getType().isStaff()
                ? apptConfigHelper.getStaffCancellationMinLeadTimeMinutes(actor.getFacilityId())
                : apptConfigHelper.getPatientCancellationMinLeadTimeMinutes(actor.getFacilityId());

        if (minLeadTimeMinutes <= 0) {
            return null;
        }

        LocalDateTime latestCancelTime = appt.getStartsAt().minusMinutes(minLeadTimeMinutes);
        if (now.isAfter(latestCancelTime)) {
            return HttpError.badRequest(ms.get(MApptMgmt.cancel_appt_outside_window_detail, minLeadTimeMinutes));
        }

        return null;
    }

    // #endregion

    // #region Slot Helper

    private void releaseSlot(ApptEntity appt, CurrentActor actor) {
        if (appt.getSlotId() == null) {
            return;
        }
        DoctorSlotEntity slot = doctorSlotRepo.findById(appt.getSlotId())
                .orElseThrow(() -> new DataInConsistentException("Slot not found for slotId: " + appt.getSlotId()));
        Long staffId = actor.getType().isStaff() ? actor.getId() : null;
        apptSlotMgmtHelper.releaseSlot(slot, staffId);
    }

    // #endregion
}
