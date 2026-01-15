package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCancelReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCancellationWindow;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.RefundCalculation;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Service for handling user-initiated appointment cancellations.
 * Supports both staff and patient actors.
 * 
 * <p>Delegates core cancellation logic to {@link ApptCancellationHelper#performApptCancellation}
 * which is the single source of truth for cancellation operations.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ApptCancelService {

    private final DoctorSlotRepo doctorSlotRepo;
    private final ApptCancellationHelper apptCancellationHelper;
    private final ApptDetailsHelper apptDetailsHelper;
    private final ApptRefundHelper apptRefundHelper;
    private final ApptHelper apptHelper;
    private final AppMessageSource ms;


    //#region Cancel Appointment

    /**
     * Cancels an appointment and processes refund if applicable.
     * Uses READ_COMMITTED isolation to prevent dirty reads during slot validation.
     *
     * <p>Flow:
     * <ol>
     *   <li>Validate permission and status</li>
     *   <li>Check cancellation window</li>
     *   <li>Validate custom refund amount (staff only)</li>
     *   <li>Perform cancellation via helper</li>
     *   <li>Register async post-commit event</li>
     * </ol>
     * </p>
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails cancelAppt(@NotNull CurrentActor actor, @Valid ApptCancelReq req) {
        // Trim all strings
        StringTrimmer.trimAllStringsToNull(req);

        LocalDateTime now = LocalDateTime.now();

        // Fetch appointment with permission and status checks
        ApptEntity apptEntity = apptCancellationHelper.getApptWithCancelPermissionAndStatusCheckOrThrow(
                actor, req.getApptId(), MApptMgmt.cancel_appt_failed_title);

        // Validate cancellation window
        ApptCancellationWindow cancellationWindow = apptCancellationHelper.getCancellationWindow(
                actor.getFacilityId(), actor.getType(), now, apptEntity.getStartsAt());
        if (!cancellationWindow.isAllowed()) {
            throw failCancelAppt(HttpError.badRequest(cancellationWindow.getNotAllowedMessage()));
        }

        // Fetch payment entity if not free appointment
        ApptPaymentEntity apptPaymentEntity = fetchPaymentEntityIfApplicable(apptEntity);

        // Validate and compute refund amount
        RefundCalculation refundCalculation = calculateRefundIfApplicable(apptEntity, apptPaymentEntity, now);
        BigDecimal finalRefundAmount = validateAndGetFinalRefundAmount(
                actor, apptEntity, apptPaymentEntity, refundCalculation, req, now);

        // Fetch slot
        DoctorSlotEntity slot = doctorSlotRepo.findById(apptEntity.getSlotId())
                .orElseThrow(() -> new DataInConsistentException("Slot not found for slotId: " + apptEntity.getSlotId()));

        // Perform cancellation via the single source helper method
        apptCancellationHelper.performApptCancellation(
                apptEntity,
                apptPaymentEntity,
                slot,
                refundCalculation,
                finalRefundAmount,
                req.getAmountEditedReason(),
                now,
                actor.getId(),
                actor.getType(),
                req.getCancellationReason()
        );

        // Register async post-commit event for notifications
        apptCancellationHelper.registerCancellationEvent(apptEntity.getApptId());

        return apptDetailsHelper.buildApptDetails(apptEntity);
    }

    //#endregion


    //#region Refund Calculation & Validation

    /**
     * Fetches the payment entity if applicable (not a free appointment).
     */
    private ApptPaymentEntity fetchPaymentEntityIfApplicable(ApptEntity apptEntity) {
        if (Boolean.TRUE.equals(apptEntity.getIsFreeAppointment())) {
            return null;
        }
        return apptHelper.getApptPaymentByIdOrThrow(apptEntity.getPaymentId());
    }

    /**
     * Calculates refund breakdown if payment was successful.
     */
    private RefundCalculation calculateRefundIfApplicable(
            ApptEntity apptEntity, ApptPaymentEntity apptPaymentEntity, LocalDateTime now) {
        if (apptPaymentEntity == null) {
            return null;
        }
        if (!ApptPaymentStatus.SUCCESS.equals(apptPaymentEntity.getStatus())) {
            return null;
        }
        return apptRefundHelper.calculateRefundBreakdown(
                apptEntity, apptPaymentEntity, apptEntity.getFacilityId(), now);
    }

    /**
     * Validates and returns the final refund amount.
     * Patients cannot set custom refund amounts - they get the calculated amount.
     * Staff can override with custom amount (up to max allowed).
     *
     * @return Final refund amount, or null if no refund applicable
     */
    private BigDecimal validateAndGetFinalRefundAmount(
            CurrentActor actor,
            ApptEntity apptEntity,
            ApptPaymentEntity apptPaymentEntity,
            RefundCalculation refundCalculation,
            ApptCancelReq req,
            LocalDateTime now) {

        // If free appointment or no payment success, no refund
        if (Boolean.TRUE.equals(apptEntity.getIsFreeAppointment()) || refundCalculation == null) {
            req.setCustomRefundAmount(null);
            req.setAmountEditedReason(null);
            return null;
        }

        // Patient: always use calculated amount
        if (actor.getType().isPatient()) {
            req.setCustomRefundAmount(null);
            req.setAmountEditedReason(null);
            return refundCalculation.getCalculatedRefundAmount();
        }

        // Staff: validate custom amount if provided
        BigDecimal customAmount = req.getCustomRefundAmount();
        if (customAmount == null) {
            // Staff didn't provide custom amount, use calculated
            return refundCalculation.getCalculatedRefundAmount();
        }

        // Validate: custom amount cannot exceed max allowed (amount after PG fee)
        BigDecimal maxAllowed = refundCalculation.getAmountAfterPgFee();
        if (customAmount.compareTo(maxAllowed) > 0) {
            throw failCancelAppt(HttpError.badRequest(
                    ms.get(MApptMgmt.refund_amount_exceeds_maximum, maxAllowed)));
        }

        // Validate: custom amount cannot be negative
        if (customAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw failCancelAppt(HttpError.badRequest(
                    ms.get(MApptMgmt.refund_amount_cannot_be_negative)));
        }

        return customAmount;
    }

    //#endregion


    //#region Error Helper

    /**
     * Helper method to wrap HttpError into an HttpException with a standardized title.
     */
    private HttpException failCancelAppt(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.cancel_appt_failed_title), error);
    }

    //#endregion
}
