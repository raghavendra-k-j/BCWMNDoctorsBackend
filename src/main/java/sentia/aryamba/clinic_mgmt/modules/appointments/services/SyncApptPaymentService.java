package sentia.aryamba.clinic_mgmt.modules.appointments.services;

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
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.SyncApptPaymentRes;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGPayment;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGOrderService;

import java.util.List;

/**
 * Service for manual payment synchronization.
 * Used when both client callback and webhook fail to capture payment.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class SyncApptPaymentService {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final PGOrderService pgOrderService;
    private final ApptConfirmHelper apptConfirmHelper;
    private final AppMessageSource ms;


    //#region Main Entry Point

    /**
     * Synchronizes payment status from Razorpay and captures if authorized.
     * Uses pessimistic locking to prevent race conditions.
     */
    @Transactional
    public SyncApptPaymentRes syncPayment(@NotNull Long apptId) {
        log.info("Starting payment sync for apptId: {}", apptId);

        // Acquire pessimistic lock on appointment
        ApptEntity appt = apptRepo.findByIdWithLock(apptId).orElse(null);
        if (appt == null) {
            throw failSync(HttpError.notFound(ms.get(MApptMgmt.appt_not_found_common_detail)));
        }

        // Validate: Not a free appointment
        if (appt.getIsFreeAppointment()) {
            throw failSync(HttpError.badRequest(ms.get(MApptMgmt.capture_appt_payment_free_appt_detail)));
        }

        // Acquire pessimistic lock on payment
        ApptPaymentEntity payment = apptPaymentRepo.findByIdWithLock(appt.getPaymentId()).orElse(null);
        if (payment == null) {
            throw failSync(HttpError.notFound(ms.get(MApptMgmt.appt_payment_not_found_common_detail)));
        }

        // Idempotency: Already captured, return success
        if (ApptPaymentStatus.SUCCESS.equals(payment.getStatus())) {
            log.info("Payment already captured for apptId: {}", apptId);
            return SyncApptPaymentRes.builder().success(true).build();
        }

        // Only sync if payment is PENDING
        if (!ApptPaymentStatus.PENDING.equals(payment.getStatus())) {
            log.warn("Cannot sync payment for apptId: {} - status is {}", apptId, payment.getStatus());
            throw failSync(HttpError.badRequest(ms.get(MApptMgmt.sync_appt_payment_invalid_status_detail)));
        }

        // Fetch payments from Razorpay
        Long facilityId = appt.getFacilityId();
        String pgOrderId = payment.getPgOrderId();
        List<PGPayment> pgPayments = pgOrderService.getPaymentsForOrder(facilityId, pgOrderId);

        // Find authorized or captured payment
        PGPayment targetPayment = findTargetPayment(pgPayments);
        if (targetPayment == null) {
            log.info("No authorized/captured payment found for orderId: {}", pgOrderId);
            return SyncApptPaymentRes.builder().success(false).build();
        }

        // Check if payment failed at Razorpay
        if (PGPaymentStatus.FAILED.equals(targetPayment.getStatus())) {
            log.info("Payment failed at Razorpay for orderId: {}", pgOrderId);
            return SyncApptPaymentRes.builder().success(false).build();
        }

        // If already captured at Razorpay, just update our records
        if (PGPaymentStatus.CAPTURED.equals(targetPayment.getStatus())) {
            log.info("Payment already captured at Razorpay for orderId: {}, syncing local records", pgOrderId);
            syncLocalRecordsOnly(appt, payment, targetPayment);
            return SyncApptPaymentRes.builder().success(true).build();
        }

        // If authorized at Razorpay, capture it
        if (PGPaymentStatus.AUTHORIZED.equals(targetPayment.getStatus())) {
            log.info("Capturing authorized payment for orderId: {}", pgOrderId);
            apptConfirmHelper.finalizePaymentCapture(appt, payment, targetPayment.getPgPaymentRefId());
            return SyncApptPaymentRes.builder().success(true).build();
        }

        // PENDING at Razorpay - customer hasn't paid yet
        log.info("Payment still pending at Razorpay for orderId: {}", pgOrderId);
        return SyncApptPaymentRes.builder().success(false).build();
    }
    //#endregion


    //#region Helper Methods

    /**
     * Finds an authorized or captured payment from the list.
     * Prioritizes CAPTURED > AUTHORIZED > FAILED.
     */
    private PGPayment findTargetPayment(List<PGPayment> pgPayments) {
        if (pgPayments == null || pgPayments.isEmpty()) {
            return null;
        }

        PGPayment captured = null;
        PGPayment authorized = null;
        PGPayment failed = null;

        for (PGPayment p : pgPayments) {
            if (PGPaymentStatus.CAPTURED.equals(p.getStatus())) {
                captured = p;
            } else if (PGPaymentStatus.AUTHORIZED.equals(p.getStatus())) {
                authorized = p;
            } else if (PGPaymentStatus.FAILED.equals(p.getStatus())) {
                failed = p;
            }
        }

        // Priority: CAPTURED > AUTHORIZED > FAILED
        if (captured != null) return captured;
        if (authorized != null) return authorized;
        return failed;
    }

    /**
     * Syncs local records when payment is already captured at Razorpay.
     * Updates payment and appointment status without calling Razorpay capture API.
     */
    private void syncLocalRecordsOnly(ApptEntity appt, ApptPaymentEntity payment, PGPayment pgPayment) {
        apptConfirmHelper.markPaymentSuccess(payment, pgPayment.getPgPaymentRefId(), pgPayment.getFee());
        apptConfirmHelper.markApptConfirmed(appt);
    }

    private HttpException failSync(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.sync_appt_payment_failed_title), error);
    }
    //#endregion
}
