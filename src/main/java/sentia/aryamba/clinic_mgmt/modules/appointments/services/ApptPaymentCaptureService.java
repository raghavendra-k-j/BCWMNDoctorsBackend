package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CaptureApptPaymentReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.exceptions.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGOrder;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGOrderStatus;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.VerifyPaymentSignatureReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGOrderService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;

/**
 * Service responsible for capturing payment status from the payment gateway and confirming appointments.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ApptPaymentCaptureService {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final PGOrderService pgOrderService;
    private final ApptDetailsHelper apptDetailsHelper;
    private final ApptConfirmationHelper apptConfirmationHelper;
    private final ApptConfirmedEventService apptConfirmedEventService;
    private final AppMessageSource ms;

    //#region Public Entry Points

    /**
     * Captures payment after verifying the signature and confirms the appointment if successful.
     * No authentication required - signature verification ensures payment authenticity.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails capturePayment(@NotNull Long apptId, @NotNull @Validated CaptureApptPaymentReq req) {
        // Retrieve and validate the existence of the appointment
        ApptEntity appt = apptRepo.findById(apptId).orElse(null);
        if (appt == null) {
            throw HttpException.notFound(ms.get(MApptMgmt.capture_payment_failed_title), ms.get(MApptMgmt.capture_payment_not_found_detail));
        }

        // Execute payment capture logic with signature verification
        var resEither = doCapturePayment(appt, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MApptMgmt.capture_payment_failed_title), resEither.getError());
        }
        return resEither.getValue();
    }

    //#endregion

    //#region Core Capture Logic

    /**
     * Validates the payment request, verifies signature, and confirms the appointment.
     */
    private ResEither<HttpError, ApptDetails> doCapturePayment(ApptEntity appt, CaptureApptPaymentReq req) {
        Long apptId = appt.getApptId();

        // Skip payment capture for free appointments
        if (Boolean.TRUE.equals(appt.getIsFreeAppointment())) {
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.capture_payment_free_appointment_detail)));
        }

        // Retrieve the associated payment record
        ApptPaymentEntity payment = apptPaymentRepo.findFirstByApptId(apptId).orElse(null);
        if (payment == null) {
            return ResEither.error(HttpError.notFound(ms.get(MApptMgmt.capture_payment_no_payment_entity_detail)));
        }

        // Ensure a valid payment gateway reference exists
        if (payment.getPgOrderId() == null) {
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.capture_payment_no_pg_ref_detail)));
        }

        // Validate that the order ID from request matches the stored PG reference
        if (!payment.getPgOrderId().equals(req.getPgOrderId())) {
            log.warn("Order ID mismatch for apptId: {}. Expected: {}, Received: {}", apptId, payment.getPgOrderId(), req.getPgOrderId());
            return ResEither.error(HttpError.badRequest("Order ID does not match the payment record."));
        }

        // Verify payment signature to ensure authenticity
        VerifyPaymentSignatureReq signatureReq = VerifyPaymentSignatureReq.builder()
                .pgOrderId(payment.getPgOrderId())
                .pgPaymentId(req.getPgPaymentId())
                .pgSignature(req.getPgSignature())
                .build();

        boolean isSignatureValid = pgOrderService.verifyPaymentSignature(appt.getFacilityId(), signatureReq);
        if (!isSignatureValid) {
            log.warn("Payment signature verification failed for apptId: {}, orderId: {}", apptId, req.getPgOrderId());
            return ResEither.error(HttpError.badRequest("Payment verification failed. Invalid signature."));
        }

        // Idempotency: Avoid reprocessing if payment is already successful
        if (ApptPaymentStatus.SUCCESS.equals(payment.getStatus())) {
            log.debug("Payment already successful for apptId: {}, returning current details", apptId);
            return ResEither.value(apptDetailsHelper.buildApptDetails(appt));
        }

        // Fetch the latest order details directly from the payment gateway
        PGOrder pgOrder;
        try {
            pgOrder = pgOrderService.getOrderById(appt.getFacilityId(), payment.getPgOrderId());
        } catch (PaymentGatewayException e) {
            log.error("Failed to fetch order details for pgRefId: {}, apptId: {}", payment.getPgOrderId(), apptId, e);
            return ResEither.error(HttpError.serverError(ms.get(MApptMgmt.capture_payment_pg_error_detail)));
        }

        PGOrderStatus pgStatus = pgOrder.getStatus();
        log.info("PG order status for apptId: {}, pgRefId: {}, status: {}", apptId, payment.getPgOrderId(), pgStatus);

        // Verify that the payment has officially completed (PAID) status
        if (pgStatus != PGOrderStatus.PAID) {
            log.info("Payment not completed for apptId: {}, pgStatus: {}", apptId, pgStatus);
            return ResEither.value(apptDetailsHelper.buildApptDetails(appt));
        }

        // Proceed with confirmation now that payment is verified
        log.info("Payment successful for apptId: {}, proceeding with confirmation", apptId);

        // Update local payment status to reflect success and store payment ID for refunds
        payment.setStatus(ApptPaymentStatus.SUCCESS);
        payment.setPgPaymentId(req.getPgPaymentId());
        apptPaymentRepo.save(payment);

        // Confirm appointment to finalize the booking
        if (!ApptStatus.CONFIRMED.equals(appt.getStatus())) {
            confirmAppointment(appt);
        } else {
            log.info("Appointment already confirmed for apptId: {}, skipping confirmation", apptId);
        }

        // Trigger post-commit events (e.g., notifications)
        final Long confirmedApptId = appt.getApptId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptConfirmedEventService.handle(confirmedApptId);
            }
        });

        return ResEither.value(apptDetailsHelper.buildApptDetails(appt));
    }

    //#endregion

    //#region Helper Methods

    /**
     * Finalizes the appointment booking and triggers confirmation workflows.
     */
    private void confirmAppointment(ApptEntity appt) {
        // Retrieve the slot to link with the confirmed appointment
        DoctorSlotEntity slot = doctorSlotRepo.findById(appt.getSlotId())
                .orElseThrow(() -> new DataInConsistentException("Slot not found for slotId: " + appt.getSlotId()));

        // Delegate to helper to manage complex confirmation logic (no updater ID for unauthenticated capture)
        apptConfirmationHelper.confirmApptAfterPayment(appt, slot, null);
    }

    //#endregion
}

