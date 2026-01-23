package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCancelReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCancellationWindow;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.RefundCalculation;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Service for handling user-initiated appointment cancellations.
 * Supports both staff and patient actors.
 * 
 * <p>Uses PESSIMISTIC WRITE locks to prevent race conditions with payment acceptance.
 * Lock order: ApptEntity -> ApptPaymentEntity -> DoctorSlotEntity</p>
 * 
 * <p>Delegates core cancellation logic to {@link ApptCancellationHelper#performApptCancellation}
 * which is the single source of truth for cancellation operations.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ApptCancelService {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final ApptCancellationHelper apptCancellationHelper;
    private final ApptDetailsHelper apptDetailsHelper;
    private final ApptRefundHelper apptRefundHelper;
    private final StaffAccessService staffAccessService;
    private final ApptConfigHelper apptConfigHelper;
    private final AppMessageSource ms;


    //#region Cancel Appointment

    /**
     * Cancels an appointment and processes refund if applicable.
     * Uses READ_COMMITTED isolation with PESSIMISTIC WRITE locks to prevent race conditions.
     *
     * <p>Flow:
     * <ol>
     *   <li>Simple permission check (without lock)</li>
     *   <li>Acquire locks: ApptEntity -> ApptPaymentEntity -> DoctorSlotEntity</li>
     *   <li>Validate status and cancellation window (with locked entities)</li>
     *   <li>Validate custom refund amount (staff only)</li>
     *   <li>Perform cancellation via helper</li>
     *   <li>Register async post-commit event</li>
     * </ol>
     * </p>
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails cancelAppt(@NotNull CurrentActor actor, @Valid ApptCancelReq req) {
        StringTrimmer.trimAllStringsToNull(req);
        LocalDateTime now = LocalDateTime.now();
        Long apptId = req.getApptId();

        // Step 1: Simple permission check (without acquiring locks)
        validatePermissionBeforeLock(actor, apptId);

        // Step 2: Acquire locks in strict order to prevent deadlocks
        // LOCK STEP 1: ApptEntity
        ApptEntity apptEntity = apptRepo.findByIdForExclusiveWrite(apptId).orElse(null);
        if (apptEntity == null) {
            throw failCancelAppt(HttpError.notFound(ms.get(MApptMgmt.common_appt_not_found_detail)));
        }

        // LOCK STEP 2: ApptPaymentEntity (skip for free appointments)
        ApptPaymentEntity apptPaymentEntity = null;
        if (!Boolean.TRUE.equals(apptEntity.getIsFreeAppointment()) && apptEntity.getApptPaymentId() != null) {
            apptPaymentEntity = apptPaymentRepo.findByApptIdForExclusiveWrite(apptId).orElse(null);
            if (apptPaymentEntity == null) {
                var ex = new DataIntegrityException("Appointment payment record not found for ID: " + apptId);
                ex.setSeverity(Severity.CRITICAL);
                throw ex;
            }
        }

        // LOCK STEP 3: DoctorSlotEntity
        DoctorSlotEntity doctorSlotEntity = doctorSlotRepo.findBySlotIdForExclusiveWrite(apptEntity.getSlotId()).orElse(null);
        if (doctorSlotEntity == null) {
            var ex = new DataIntegrityException("Doctor slot not found for appointment ID: " + apptId);
            ex.setSeverity(Severity.CRITICAL);
            throw ex;
        }

        // Step 3: Full validation with locked entities
        validateStatusAndCancellationWindow(actor, apptEntity, now);

        // Step 4: Calculate and validate refund
        RefundCalculation refundCalculation = calculateRefundIfApplicable(apptEntity, apptPaymentEntity, now);
        BigDecimal finalRefundAmount = validateAndGetFinalRefundAmount(
                actor, apptEntity, apptPaymentEntity, refundCalculation, req, now);

        // Step 5: Perform cancellation via the single source helper method
        apptCancellationHelper.performApptCancellation(
                apptEntity,
                apptPaymentEntity,
                doctorSlotEntity,
                refundCalculation,
                finalRefundAmount,
                req.getAmountEditedReason(),
                now,
                actor.getId(),
                actor.getType(),
                req.getCancellationReason()
        );

        // Step 6: Register async post-commit event for notifications
        apptCancellationHelper.registerCancellationEvent(apptEntity.getApptId());

        return apptDetailsHelper.buildApptDetails(apptEntity);
    }

    //#endregion


    //#region Permission & Validation

    /**
     * Simple permission check before acquiring locks.
     * Staff: check ONLINE_APPOINTMENTS_CANCEL permission
     * Patient: check appointment belongs to them
     */
    private void validatePermissionBeforeLock(CurrentActor actor, Long apptId) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), Permissions.ONLINE_APPOINTMENTS_CANCEL);
        } else if (actor.getType().isPatient()) {
            // Check if patient self-cancellation is enabled
            boolean selfCancellationEnabled = apptConfigHelper.isPatientSelfCancellationEnabled(actor.getFacilityId());
            if (!selfCancellationEnabled) {
                throw failCancelAppt(HttpError.forbidden(
                        ms.get(MApptMgmt.cancel_appt_self_cancellation_disabled_detail)));
            }
            // Check if appointment belongs to patient
            boolean exists = apptRepo.existsByPatientIdAndApptId(actor.getActorId(), apptId);
            if (!exists) {
                throw failCancelAppt(HttpError.forbidden(
                        ms.get(MApptMgmt.cancel_appt_not_own_appointment_detail)));
            }
        }
    }

    /**
     * Validates appointment status and cancellation window with locked entity.
     */
    private void validateStatusAndCancellationWindow(CurrentActor actor, ApptEntity apptEntity, LocalDateTime now) {
        // Validate status is cancellable
        if (!apptCancellationHelper.isInCancelledAllowedStatus(apptEntity.getStatus())) {
            throw failCancelAppt(HttpError.badRequest(
                    ms.get(MApptMgmt.cancel_appt_invalid_status_detail)));
        }

        // Validate cancellation window
        ApptCancellationWindow cancellationWindow = apptCancellationHelper.getCancellationWindow(
                actor.getFacilityId(), actor.getType(), now, apptEntity.getStartsAt());
        if (!cancellationWindow.isAllowed()) {
            throw failCancelAppt(HttpError.badRequest(cancellationWindow.getNotAllowedMessage()));
        }
    }

    //#endregion


    //#region Refund Calculation & Validation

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
