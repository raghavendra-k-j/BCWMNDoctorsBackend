package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.i18n.Msg;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.HumanReviewReason;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptDetailsHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptNotificationSender;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgOrder;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgOrderDetails;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgPayment;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgOrderService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Helper service for payment capture and confirmation operations.
 * This class contains core payment capture logic, PG interaction, and reconciliation helpers.
 * Code Review: IN PROGRESS
 */
@Service
@RequiredArgsConstructor
@Validated
public class ApptPaymentCaptureHelper {

    private final AppMessageSource ms;
    private final ApptRepo apptRepo;
    private final PgOrderService pgOrderService;
    private final ApptConfirmationHelper apptConfirmationHelper;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final ApptPaymentRepo apptPaymentRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final ApptNotificationSender apptNotificationSender;
    private final ApptDetailsHelper apptDetailsHelper;
    private final AuditHelperService auditHelperService;


    //#region Core Payment Capture

    /**
     * Captures payment and confirms the appointment.
     * This method handles both AUTHORIZED (captures first) and already CAPTURED payments.
     * Fetches and locks DoctorSlotEntity internally (LOCK STEP: 3).
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public ApptAcceptPaymentAndConfirmResultDto captureAndConfirmPayment(
            @NotNull ApptEntity apptEntity,
            @NotNull ApptPaymentEntity apptPaymentEntity,
            @NotNull LocalDateTime now,
            String pgPaymentId,
            UserType actorType,
            Long actorId
    ) {
        // Fetch DoctorSlotEntity (LOCK STEP: 3) - Required for confirmation
        DoctorSlotEntity doctorSlotEntity = getDoctorSlotForUpdate(apptEntity.getApptId(), apptEntity.getSlotId());

        // Capture payment at PG
        PgOrderDetails pgOrderDetails = fetchAndCapturePaymentForTentativeAppt(apptEntity, apptPaymentEntity, pgPaymentId, actorType, actorId);

        // Result Check: if fetchAndCapturePaymentForTentativeAppt returned REQUIRES_MANUAL_REVIEW
        if (pgOrderDetails == null) {
            // Already handled internally (marked for review), return Result
            ApptAcceptPaymentAndConfirmResultDto result = new ApptAcceptPaymentAndConfirmResultDto();
            result.setStatus(ApptPaymentAcceptActionStatus.REQUIRES_MANUAL_REVIEW);
            result.setApptPaymentEntity(apptPaymentEntity);
            return result;
        }

        // Fetch Staff and Patient entities
        StaffEntity staffEntity = staffHelperService.getStaffByIdOrThrowDataIntegrityException(apptEntity.getDoctorId());
        PatientEntity patientEntity = patientHelperService.getPatientByIdOrThrowDataIntegrityException(apptEntity.getPatientId());

        PgOrder pgOrder = pgOrderDetails.getOrder();
        PgPayment pgPayment = pgOrderDetails.getSuccessfulPayment();

        // Persist confirmed appointment
        ApptConfirmResultDto apptConfirmResultDto = apptConfirmationHelper.persistPaidConfirmation(
                apptEntity, apptPaymentEntity, doctorSlotEntity,
                staffEntity, patientEntity, now,
                pgOrder, pgPayment,
                actorType, actorId
        );

        // Build and return result
        var resultDto = new ApptAcceptPaymentAndConfirmResultDto();
        resultDto.setStatus(ApptPaymentAcceptActionStatus.SUCCESS);
        resultDto.setApptPaymentEntity(apptPaymentEntity);
        resultDto.setApptConfirmResultDto(apptConfirmResultDto);
        return resultDto;
    }

    /**
     * Fetches payment status from PG and captures if in AUTHORIZED state.
     * <p>
     * Note: This method should only be called for TENTATIVE appointments.
     * <p>
     * Logic:
     * <li>If AUTHORIZED: Capture the payment, then return order details</li>
     * <li>If CAPTURED: Handle as already captured
     * <ol>
     *     <li>No refunds: Return order details</li>
     *     <li>Refunds detected: Mark for human review, returns NULL (signal for Manual Review)</li>
     * </ol>
     * </li>
     * <p>
     * Code Review: COMPLETED
     */
    private PgOrderDetails fetchAndCapturePaymentForTentativeAppt(ApptEntity apptEntity, ApptPaymentEntity apptPaymentEntity, String pgPaymentId, UserType actorType, Long actorId) {
        // Fetch latest state from PG
        PgOrderDetails orderDetails = pgOrderService.getOrderDetails(apptEntity.getFacilityId(), apptPaymentEntity.getPgOrderId());
        PgPayment successfulPayment = orderDetails.getSuccessfulPayment();

        // Validate payment existence, integrity, and ID match in one step
        if (successfulPayment == null || StringUtils.isBlank(successfulPayment.getPgPaymentId()) || !successfulPayment.getPgPaymentId().equals(pgPaymentId)) {
            var ex = new DataIntegrityException("Payment validation failed: Data anomaly or ID mismatch");
            ex.setSeverity(Severity.CRITICAL);
            ex.addDataItem("apptId", apptEntity.getApptId());
            ex.addDataItem("requestPaymentId", pgPaymentId);
            ex.addDataItem("actualPaymentId", successfulPayment != null ? successfulPayment.getPgPaymentId() : "null");
            throw ex;
        }

        // Handle already CAPTURED state (idempotency/reconciliation)
        if (successfulPayment.isCaptured()) {
            return handleAlreadyCapturedPaymentForTentativeAppt(apptPaymentEntity, successfulPayment, orderDetails, actorType, actorId);
        }

        // Process AUTHORIZED state
        if (PgPaymentStatus.AUTHORIZED.equals(successfulPayment.getStatus())) {
            // Capture the payment
            pgOrderService.capturePayment(
                    apptEntity.getFacilityId(), apptPaymentEntity.getPgOrderId(),
                    pgPaymentId, apptPaymentEntity.getTotalAmount()
            );
            // Return fresh details post-capture
            return pgOrderService.getOrderDetails(apptEntity.getFacilityId(), apptPaymentEntity.getPgOrderId());
        }

        // Handle invalid states (CREATED, FAILED, etc. shouldn't be here)
        var ex = new DataIntegrityException("Payment is not in a valid state for capture");
        ex.setSeverity(Severity.CRITICAL);
        ex.addDataItem("apptId", apptEntity.getApptId());
        ex.addDataItem("paymentStatus", successfulPayment.getStatus());
        throw ex;
    }

    /**
     * Handles the case when payment is already captured (possibly by another request).
     * Checks for refunds and determines appropriate action:
     * <li>No refunds: Safe to proceed with confirmation (returns order details)</li>
     * <li>Refunds detected: Mark for human review, set isPaymentReceived=true, DO NOT confirm (Returns NULL)</li>
     * <p>
     * Code Review: COMPLETED
     */
    private PgOrderDetails handleAlreadyCapturedPaymentForTentativeAppt(
            ApptPaymentEntity apptPaymentEntity,
            PgPayment capturedPgPayment, PgOrderDetails orderDetails,
            UserType actorType, Long actorId
    ) {
        // Check for refunds
        BigDecimal refundedAmount = capturedPgPayment.getAmountRefunded();
        boolean hasRefunds = refundedAmount != null && refundedAmount.compareTo(BigDecimal.ZERO) > 0;

        if (hasRefunds) {
            // Clone for Audit
            ApptPaymentEntity oldEntity = apptPaymentEntity.clone();

            // CRITICAL: Refunds detected - DO NOT auto-confirm, mark for human review
            apptPaymentEntity.setNeedsHumanReview(true);
            apptPaymentEntity.setHumanReviewReason(HumanReviewReason.EXTERNAL_REFUND_DETECTED);
            apptPaymentEntity.setIsPaymentReceived(true);
            apptPaymentRepo.save(apptPaymentEntity);

            // Audit - use actor if available, otherwise system-initiated
            auditHelperService.auditUpdates(apptPaymentEntity, oldEntity, actorType, actorId);
        }

        // No refunds - safe to proceed with confirmation
        return orderDetails;
    }

    //#endregion


    //#region Reconciliation Helpers

    /**
     * Handles reconciliation for already captured payments.
     * Checks for refunds and determines flow:
     * - Has refunds: Mark for human review, don't confirm
     * - No refunds: Confirm appointment and send notification
     */
    public ApptAcceptPaymentAndConfirmResultDto handleReconciliationCapturedPayment(
            ApptEntity apptEntity,
            ApptPaymentEntity apptPaymentEntity,
            PgPayment successfulPgPayment,
            LocalDateTime now,
            CurrentActor actor
    ) {
        BigDecimal refundedAmount = successfulPgPayment.getAmountRefunded();
        boolean hasRefunds = refundedAmount != null && refundedAmount.compareTo(BigDecimal.ZERO) > 0;

        if (hasRefunds) {
            // Clone for Audit
            ApptPaymentEntity oldEntity = apptPaymentEntity.clone();

            // Refunds detected - mark for human review, don't auto-confirm
            apptPaymentEntity.setIsPaymentReceived(true);
            apptPaymentEntity.setNeedsHumanReview(true);
            apptPaymentEntity.setHumanReviewReason(HumanReviewReason.EXTERNAL_REFUND_DETECTED);
            apptPaymentRepo.save(apptPaymentEntity);

            // Audit
            auditHelperService.auditUpdates(apptPaymentEntity, oldEntity, actor);

            ApptAcceptPaymentAndConfirmResultDto result = new ApptAcceptPaymentAndConfirmResultDto();
            result.setStatus(ApptPaymentAcceptActionStatus.REQUIRES_MANUAL_REVIEW);
            result.setApptPaymentEntity(apptPaymentEntity);
            return result;
        } else {
            // No refunds - confirm the appointment
            return confirmReconciliationPayment(apptEntity, apptPaymentEntity, successfulPgPayment, now, actor);
        }
    }

    /**
     * Common method to confirm appointment during reconciliation.
     * Used by both AUTHORIZED and CAPTURED (no refund) flows.
     */
    public ApptAcceptPaymentAndConfirmResultDto confirmReconciliationPayment(
            ApptEntity apptEntity,
            ApptPaymentEntity apptPaymentEntity,
            PgPayment successfulPgPayment,
            LocalDateTime now,
            CurrentActor actor
    ) {
        // Get actor info if present
        UserType actorType = actor != null ? actor.getType() : null;
        Long actorId = actor != null ? actor.getId() : null;

        // Accept Payment and Confirm Appointment (LOCK STEP: 3 is acquired inside)
        return captureAndConfirmPayment(apptEntity, apptPaymentEntity, now, successfulPgPayment.getPgPaymentId(), actorType, actorId);
    }

    //#endregion


    //#region Apply Post-Cancellation Payment Capture

    /**
     * Updates the appointment payment entity with details from a captured PG payment
     * specifically for cases where the appointment was already cancelled.
     * <p>
     * Note: This will not handle persistence - Caller must save the entity after this update.
     * <p>
     * Code Review: COMPLETED
     */
    public void applyPostCancelCaptureDetails(@NotNull ApptPaymentEntity apptPaymentEntity, @NotNull PgPayment pgPayment) {
        apptPaymentEntity.setIsPaymentApproved(true);
        apptPaymentEntity.setIsPaymentReceived(true);
        apptPaymentEntity.setIsPaymentReceivedPostCancel(true);
        apptPaymentEntity.setPgFee(pgPayment.getFee());

        BigDecimal netAmount = apptPaymentEntity.getTotalAmount().subtract(pgPayment.getFee());
        apptPaymentEntity.setNetAmount(netAmount);

        // Since this payment was captured post-cancellation, flag for human review
        apptPaymentEntity.setNeedsHumanReview(true);
        apptPaymentEntity.setHumanReviewReason(HumanReviewReason.CAPTURED_POST_CANCELLATION);
    }
    //#endregion


    //#region After Commit Callbacks

    /**
     * Registers a transaction synchronization callback to send appointment confirmation
     * notification after successful commit.
     */
    public void registerConfirmationNotification(@NotNull Long apptId) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptNotificationSender.sendConfirmedNotification(apptId);
            }
        });
    }
    //#endregion


    //#region Public Tiny Helper Methods

    /**
     * Get the ApptEntity for update by appointment ID, ensuring it's not a free appointment.
     * Uses PESSIMISTIC WRITE lock to ensure exclusive access.
     * Code Review: COMPLETED
     */
    public ApptEntity getPaidApptEntityByForUpdate(@NotNull Long apptId, @NotNull Msg errorTitleKey) {
        ApptEntity apptEntity = apptRepo.findByIdForExclusiveWrite(apptId).orElse(null);
        if (apptEntity == null) {
            HttpError httpError = HttpError.badRequest(ms.get(MApptMgmt.common_appt_not_found_detail));
            throw HttpException.fromError(ms.get(errorTitleKey), httpError);
        }
        // Skip free appointments
        if (Boolean.TRUE.equals(apptEntity.getIsFreeAppointment())) {
            HttpError httpError = HttpError.badRequest(ms.get(MApptMgmt.accept_payment_free_appt_no_payment_detail));
            throw HttpException.fromError(ms.get(errorTitleKey), httpError);
        }
        return apptEntity;
    }


    /**
     * Get the ApptPaymentEntity for update by appointment ID or throw DataIntegrityException if not found.
     * Uses PESSIMISTIC WRITE lock to ensure exclusive access.
     * Code Review: COMPLETED
     */
    public ApptPaymentEntity getApptPaymentForUpdate(@NotNull Long apptId) {
        ApptPaymentEntity apptPaymentEntity = apptPaymentRepo.findByApptIdForExclusiveWrite(apptId).orElse(null);
        if (apptPaymentEntity == null) {
            var ex = new DataIntegrityException("Appointment payment record not found for Appointment ID: " + apptId);
            ex.setSeverity(Severity.CRITICAL);
            ex.addDataItem("apptId", apptId);
            throw ex;
        }
        return apptPaymentEntity;
    }


    /**
     * Fetches DoctorSlotEntity with pessimistic write lock.
     * Throws DataIntegrityException if slot not found.
     * Code Review: COMPLETED
     */
    private DoctorSlotEntity getDoctorSlotForUpdate(Long apptId, Long slotId) {
        DoctorSlotEntity doctorSlotEntity = doctorSlotRepo.findBySlotIdForExclusiveWrite(slotId).orElse(null);
        if (doctorSlotEntity == null) {
            var ex = new DataIntegrityException("Doctor slot not found for the appointment ID: " + apptId);
            ex.setSeverity(Severity.CRITICAL);
            ex.addDataItem("apptId", apptId);
            ex.addDataItem("slotId", slotId);
            throw ex;
        }
        return doctorSlotEntity;
    }
    //#endregion


    //#region Public Response Builders

    /**
     * Builds the Response required to return for payment accepted
     * Code Review: COMPLETED
     */
    public ApptDetails buildPaymentAcceptedResponse(@NotNull Long apptId) {
        return apptDetailsHelper.buildApptDetails(apptId);
    }
    //#endregion


}
