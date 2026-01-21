package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.HumanReviewReason;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.*;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgOrderService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;

import java.time.Duration;
import java.time.LocalDateTime;


/**
 * Service class for accepting the payments related to appointments.
 * Code Review: COMPLETED
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class ApptPaymentAcceptService {

    private final PgOrderService pgOrderService;
    private final ApptPaymentCaptureHelper apptPaymentCaptureHelper;
    private final ApptRepo apptRepo;
    private final ApptConfigHelper apptConfigHelper;
    private final ApptPaymentRepo apptPaymentRepo;
    private final AppMessageSource ms;
    private final AuditHelperService auditHelperService;


    //#region Accept Payment from Client App

    /**
     * Accepts payment from client app and confirms the appointment.
     * Note: This method uses PESSIMISTIC WRITE locks to ensure data integrity in concurrent scenarios.
     * Order of locks must be strictly followed to avoid deadlocks: ApptEntity -> ApptPaymentEntity -> DoctorSlotEntity
     * Code Review: COMPLETED
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails acceptPaymentFromClient(@NotNull @Valid ApptAcceptPaymentReq req) {
        // Find Facility ID from PG Order ID
        LocalDateTime now = LocalDateTime.now();
        Long facilityId = apptPaymentRepo.findFacilityIdByPgOrderId(req.getPgOrderId()).orElse(null);
        if (facilityId == null) {
            throw failClient(HttpError.badRequest(ms.get(MError.field_invalid_reasoned, "pgOrderId", "Order ID not found")));
        }

        // Verify Signature
        boolean signatureValid = pgOrderService.verifyPaymentSignature(facilityId, req.getPgOrderId(), req.getPgPaymentId(), req.getPgSignature());
        if (!signatureValid) {
            throw failClient(HttpError.badRequest(ms.get(MApptMgmt.accept_payment_signature_verification_failed_detail)));
        }

        // Fetch ApptEntity(LOCK STEP: 1)
        ApptEntity apptEntity = apptPaymentCaptureHelper.getPaidApptEntityByForUpdate(req.getApptId(), MApptMgmt.accept_payment_failed_title);

        // Fetch ApptPaymentEntity(LOCK STEP: 2)
        ApptPaymentEntity apptPaymentEntity = apptPaymentCaptureHelper.getApptPaymentForUpdate(req.getApptId());

        // Verify PG Order ID matches
        if (!apptPaymentEntity.getPgOrderId().equals(req.getPgOrderId())) {
            throw failClient(HttpError.badRequest(ms.get(MApptMgmt.accept_payment_signature_verification_failed_detail)));
        }

        // If payment is already received, Idempotently return
        if (Boolean.TRUE.equals(apptPaymentEntity.getIsPaymentReceived())) {
            return apptPaymentCaptureHelper.buildPaymentAcceptedResponse(req.getApptId());
        }

        // Check Appointment Status
        ApptStatus apptStatus = apptEntity.getStatus();
        if (ApptStatus.CANCELLED.equals(apptStatus)) {
            // TODO: Needs review - currently allowing accept payment for cancelled appts
            return handleAcceptPaymentForCancelledAppointment(apptEntity, apptPaymentEntity, now, req);
        }

        // Make sure the appointment is in TENTATIVE state
        if (!ApptStatus.TENTATIVE.equals(apptStatus)) {
            var ex = new DataIntegrityException("Appointment is not in a valid state for payment acceptance.");
            ex.setSeverity(Severity.CRITICAL);
            ex.addDataItem("apptId", req.getApptId());
            ex.addDataItem("isPaymentReceived", apptPaymentEntity.getIsPaymentReceived());
            ex.addDataItem("currentStatus", apptStatus);
            throw ex;
        }

        // Accept Payment and Confirm Appointment (LOCK STEP: 3 is acquired inside)
        ApptAcceptPaymentAndConfirmResultDto result = apptPaymentCaptureHelper.captureAndConfirmPayment(
                apptEntity,
                apptPaymentEntity,
                now,
                req.getPgPaymentId(),
                null, null
        );

        if (ApptPaymentAcceptActionStatus.SUCCESS.equals(result.getStatus())) {
            apptPaymentCaptureHelper.registerConfirmationNotification(apptEntity.getApptId());
        }

        return apptPaymentCaptureHelper.buildPaymentAcceptedResponse(req.getApptId());
    }

    /**
     * Handles payment acceptance for a cancelled appointment.
     * Logic:
     * - If payment not captured: only update pgPaymentId, isPaymentApproved=true (no capture to avoid refund costs)
     * - If payment already captured: update pgPaymentId, pgFee, isPaymentReceived=true,
     * isPaymentReceivedPostCancel=true, mark for human review with CAPTURED_POST_CANCELLATION reason
     */
    private ApptDetails handleAcceptPaymentForCancelledAppointment(ApptEntity apptEntity, ApptPaymentEntity apptPaymentEntity, LocalDateTime now, @NotNull @Valid ApptAcceptPaymentReq req) {
        // Fetch payment details from PG to check capture status
        PgOrderDetails pgOrderDetails = pgOrderService.getOrderDetails(apptEntity.getFacilityId(), req.getPgOrderId());
        PgPayment successfulPgPayment = pgOrderDetails.getSuccessfulPayment();

        // Clone for Audit
        ApptPaymentEntity oldEntity = apptPaymentEntity.clone();

        // Always update pgPaymentId since user made the payment
        apptPaymentEntity.setPgPaymentId(successfulPgPayment.getPgPaymentId());
        apptPaymentEntity.setIsPaymentApproved(true);
        apptPaymentEntity.setUpdatedAt(now);

        if (successfulPgPayment.isCaptured()) {
            // Payment was already captured (auto-capture or manual in Razorpay dashboard)
            // Mark for human review and track for refund
            apptPaymentEntity.setIsPaymentReceived(true);
            apptPaymentEntity.setIsPaymentReceivedPostCancel(true);
            apptPaymentEntity.setPgFee(successfulPgPayment.getFee());
            apptPaymentEntity.setNetAmount(apptPaymentEntity.getTotalAmount().subtract(successfulPgPayment.getFee()));
            apptPaymentEntity.setNeedsHumanReview(true);
            apptPaymentEntity.setHumanReviewReason(HumanReviewReason.CAPTURED_POST_CANCELLATION);
        }
        // If not captured: only isPaymentApproved is set (already done above)
        // We intentionally do NOT capture to avoid refund processing costs

        apptPaymentRepo.save(apptPaymentEntity);

        // Audit - system-initiated (triggered by client, no specific staff actor)
        auditHelperService.auditUpdatesAsSystem(apptPaymentEntity, oldEntity);

        return apptPaymentCaptureHelper.buildPaymentAcceptedResponse(apptEntity.getApptId());
    }


    /***
     * Return user-friendly HttpException for client failures.
     * Code Review: COMPLETED
     * */
    private HttpException failClient(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.accept_payment_failed_title), error);
    }

    //#endregion


    //#region Accept Payment from PG Webhook

    /**
     * Accepts the payment captured from PG webhook and confirms the appointment.
     * Note: This method uses PESSIMISTIC WRITE locks to ensure data integrity in concurrent scenarios.
     * Order of locks must be strictly followed to avoid deadlocks: ApptEntity -> ApptPaymentEntity -> DoctorSlotEntity
     * <p>
     * IMPORTANT: This method returns gracefully (no exceptions) for error scenarios to prevent
     * Razorpay from disabling the webhook after 24 hours of failures.
     * Code Review: IN PROGRESS
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void acceptPaymentFromWebhook(@NotBlank String rawJsonPayload, @NotNull PgWebhookEvent pgWebhookEvent, @NotBlank String signature) {
        VerifyPgWebhookResult verifiedResult = verifyRequestAndGetPgPayment(rawJsonPayload, pgWebhookEvent, signature);
        if (verifiedResult == null) {
            // Verification failed - already logged, return gracefully
            return;
        }

        Long apptId = verifiedResult.apptId();
        PgPayment pgPayment = verifiedResult.pgPayment();

        // Fetch ApptEntity(LOCK STEP: 1)
        ApptEntity apptEntity = apptRepo.findByIdForExclusiveWrite(apptId).orElse(null);
        if (apptEntity == null) {
            log.warn("Webhook: Appointment not found for ID: {}", apptId);
            return;
        }

        // Fetch ApptPaymentEntity(LOCK STEP: 2)
        ApptPaymentEntity apptPaymentEntity = apptPaymentRepo.findByApptIdForExclusiveWrite(apptId).orElse(null);
        if (apptPaymentEntity == null) {
            log.warn("Webhook: Appointment payment record not found for Appointment ID: {}", apptId);
            return;
        }

        // Check if payment is already received, If yes idempotently return
        if (Boolean.TRUE.equals(apptPaymentEntity.getIsPaymentReceived())) {
            log.debug("Webhook: Payment already received for Appointment ID: {}", apptId);
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        // Accept Payment and Confirm Appointment
        try {
            ApptAcceptPaymentAndConfirmResultDto result = apptPaymentCaptureHelper.captureAndConfirmPayment(apptEntity, apptPaymentEntity, now, pgPayment.getPgPaymentId(), null, null);

            // After Successful Commit, send notification
            if (ApptPaymentAcceptActionStatus.SUCCESS.equals(result.getStatus())) {
                apptPaymentCaptureHelper.registerConfirmationNotification(apptEntity.getApptId());
            }
        } catch (DataIntegrityException e) {
            // Log and return gracefully - these are expected in reconciliation scenarios
            log.warn("Webhook: Payment capture/reconciliation issue for Appointment ID: {}. Reason: {}", apptId, e.getMessage());
        }
    }

    /**
     * Verifies the PG webhook request and extracts {@link VerifyPgWebhookResult}.
     * Returns null if verification fails (logs the reason internally).
     * Code Review: COMPLETED
     */
    private VerifyPgWebhookResult verifyRequestAndGetPgPayment(String rawJsonPayload, PgWebhookEvent pgWebhookEvent, String signature) {
        // Make sure it's a PAYMENT_AUTHORIZED event
        if (!PGEventType.PAYMENT_AUTHORIZED.equals(pgWebhookEvent.getEventType())) {
            log.debug("Webhook: Ignoring event type: {}", pgWebhookEvent.getEventType());
            return null;
        }

        // Extract PG Payment
        PgPayment pgPayment = pgWebhookEvent.getPayment();
        if (pgPayment == null) {
            log.warn("Webhook: Payment details missing in webhook event");
            return null;
        }
        String pgOrderId = StringUtils.trimToNull(pgPayment.getPgOrderId());
        if (pgOrderId == null) {
            log.warn("Webhook: PG Order ID missing in payment details");
            return null;
        }

        // Find Facility ID from PG Order ID
        Long facilityId = apptPaymentRepo.findFacilityIdByPgOrderId(pgOrderId).orElse(null);
        if (facilityId == null) {
            log.warn("Webhook: Facility ID not found for PG Order ID: {}", pgOrderId);
            return null;
        }

        // Verify Signature
        boolean signatureValid = pgOrderService.verifyWebhookSignature(facilityId, rawJsonPayload, signature);
        if (!signatureValid) {
            log.warn("Webhook: Invalid signature for PG Order ID: {}", pgOrderId);
            return null;
        }

        Long apptId = apptPaymentRepo.findApptIdByPgOrderId(pgOrderId).orElse(null);
        if (apptId == null) {
            log.warn("Webhook: Appointment ID not found for PG Order ID: {}", pgOrderId);
            return null;
        }
        return new VerifyPgWebhookResult(facilityId, apptId, pgPayment);
    }

    /**
     * Record DTO for holding results of PG webhook verification.
     * Code Review: COMPLETED
     */
    private record VerifyPgWebhookResult(Long facilityId, Long apptId, PgPayment pgPayment) {
    }
    //#endregion


    //#region Manual Reconciliation

    /**
     * Reconciles payment status for an appointment by querying the PG directly.
     * This is intended for manual reconciliation scenarios when automatic processes fail.
     * Example:
     * - Payment was authorized but PG webhook was missed.
     * - Payment was authorized but client app failed to notify backend.
     * <p>
     * This method uses Locking to prevent multiple threads from reconciling the same appointment simultaneously.
     * Order of locks must be strictly followed to avoid deadlocks: ApptEntity -> ApptPaymentEntity -> DoctorSlotEntity
     * Code Review: IN PROGRESS
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails reconcilePaymentByApptId(CurrentActor actor, @NotNull Long apptId) {
        LocalDateTime now = LocalDateTime.now();

        // Fetch ApptEntity (LOCK STEP: 1)
        ApptEntity apptEntity = apptPaymentCaptureHelper.getPaidApptEntityByForUpdate(apptId, MApptMgmt.reconcile_accept_payment_failed_title);

        // Fetch ApptPaymentEntity (LOCK STEP: 2)
        ApptPaymentEntity apptPaymentEntity = apptPaymentCaptureHelper.getApptPaymentForUpdate(apptId);

        // Payment already received - idempotently return
        if (Boolean.TRUE.equals(apptPaymentEntity.getIsPaymentReceived())) {
            return apptPaymentCaptureHelper.buildPaymentAcceptedResponse(apptId);
        }

        // Clone for Audit (before any modifications)
        ApptPaymentEntity oldApptPaymentEntity = apptPaymentEntity.clone();

        // Rate Limit Check: Avoid excessive PG calls
        if (apptPaymentEntity.getLastPgSyncedAt() != null) {
            int minIntervalSeconds = apptConfigHelper.getPgSyncMinIntervalSeconds(apptEntity.getFacilityId());
            long secondsSinceLastSync = Duration.between(apptPaymentEntity.getLastPgSyncedAt(), now).getSeconds();
            // Too soon - return cached state
            if (secondsSinceLastSync < minIntervalSeconds) {
                return apptPaymentCaptureHelper.buildPaymentAcceptedResponse(apptId);
            }
        }

        // Fetch order details from PG
        PgOrderDetails orderDetails = pgOrderService.getOrderDetails(apptEntity.getFacilityId(), apptPaymentEntity.getPgOrderId());
        PgPayment successfulPgPayment = orderDetails.getSuccessfulPayment();

        // Update last sync time and common fields
        apptPaymentEntity.setLastPgSyncedAt(now);
        apptPaymentEntity.setUpdatedAt(now);
        if (actor != null) {
            apptPaymentEntity.setUpdatedByUserType(actor.getType());
            apptPaymentEntity.setUpdatedBy(actor.getId());
        }

        // No successful payment found at PG, update last sync time and return
        if (successfulPgPayment == null) {
            apptPaymentRepo.save(apptPaymentEntity);
            return apptPaymentCaptureHelper.buildPaymentAcceptedResponse(apptId);
        }

        // Update pgPaymentId and mark as approved (payment was authorized/captured at PG)
        apptPaymentEntity.setPgPaymentId(successfulPgPayment.getPgPaymentId());
        apptPaymentEntity.setIsPaymentApproved(true);

        // Check appointment status to determine flow
        ApptStatus apptStatus = apptEntity.getStatus();
        PgPaymentStatus paymentStatus = successfulPgPayment.getStatus();
        boolean isCaptured = PgPaymentStatus.CAPTURED.equals(paymentStatus) || successfulPgPayment.isCaptured();
        boolean isAuthorized = PgPaymentStatus.AUTHORIZED.equals(paymentStatus);

        if (ApptStatus.CANCELLED.equals(apptStatus)) {
            // Cancelled appointment - handle based on capture status
            if (isCaptured) {
                apptPaymentCaptureHelper.applyPostCancelCaptureDetails(apptPaymentEntity, successfulPgPayment);
            }
            // If AUTHORIZED only: isApproved and syncedAt are already updated above
            // No capture needed - auto-refund will handle the authorized payment
        }
        // If appointment is TENTATIVE
        else if (ApptStatus.TENTATIVE.equals(apptStatus)) {
            if (isCaptured) {
                // Already captured - check for refunds and confirm if no refunds
                ApptAcceptPaymentAndConfirmResultDto result = apptPaymentCaptureHelper.handleReconciliationCapturedPayment(apptEntity, apptPaymentEntity, successfulPgPayment, now, actor);
                if (ApptPaymentAcceptActionStatus.SUCCESS.equals(result.getStatus())) {
                    apptPaymentCaptureHelper.registerConfirmationNotification(apptId);
                }
                return apptPaymentCaptureHelper.buildPaymentAcceptedResponse(apptId);
            } else if (isAuthorized) {
                // AUTHORIZED - capture and confirm the appointment
                ApptAcceptPaymentAndConfirmResultDto result = apptPaymentCaptureHelper.confirmReconciliationPayment(apptEntity, apptPaymentEntity, successfulPgPayment, now, actor);
                if (ApptPaymentAcceptActionStatus.SUCCESS.equals(result.getStatus())) {
                    apptPaymentCaptureHelper.registerConfirmationNotification(apptId);
                }
                return apptPaymentCaptureHelper.buildPaymentAcceptedResponse(apptId);
            }
        }

        apptPaymentRepo.save(apptPaymentEntity);

        // Audit
        auditHelperService.auditUpdates(apptPaymentEntity, oldApptPaymentEntity, actor);

        return apptPaymentCaptureHelper.buildPaymentAcceptedResponse(apptId);
    }

    //#endregion


}