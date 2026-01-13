package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.exceptions.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGCapturePaymentReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGOrderService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.util.Objects;

/**
 * Handles Razorpay webhook events for appointment payments.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class CaptureApptPaymentWebhookService {

    private final ApptPaymentRepo apptPaymentRepo;
    private final ApptRepo apptRepo;
    private final RazorpayHelper razorpayHelper;
    private final RazorpayWebhookDTOMapper webhookMapper;
    private final PGConfigHelper pgConfigHelper;
    private final PGOrderService pgOrderService;
    private final ApptConfirmHelper apptConfirmHelper;
    private final PatientHelperService patientHelperService;
    private final StaffHelperService staffHelperService;


    //#region Main Entry Point

    /**
     * Routes webhook to appropriate handler based on event type.
     */
    @Transactional
    public void processWebhook(@NotBlank String payload, @NotBlank String signature) {
        RazorpayWebhookEvent event = webhookMapper.parseWebhookEvent(payload);

        if (Objects.requireNonNull(event.getEventType()) == RazorpayEventType.PAYMENT_AUTHORIZED) {
            handlePaymentAuthorized(event, payload, signature);
        } else {
            log.warn("Unknown webhook event type: {}", event.getEvent());
        }
    }
    //#endregion


    //#region Payment Authorized Handler

    /**
     * Handles payment.authorized event - captures payment and confirms appointment.
     */
    private void handlePaymentAuthorized(RazorpayWebhookEvent event, String payload, String signature) {
        // Extract payment from webhook
        RazorpayPayment rzpPayment = webhookMapper.extractPaymentFromWebhook(event);
        if (rzpPayment == null || rzpPayment.getOrderId() == null) {
            log.warn("Payment or orderId missing in webhook payload");
            return;
        }

        String pgOrderId = rzpPayment.getOrderId();
        String pgPaymentId = rzpPayment.getId();

        // Lookup payment by pgOrderId (with lock)
        ApptPaymentEntity apptPayment = apptPaymentRepo.findByPgOrderIdWithLock(pgOrderId).orElse(null);
        if (apptPayment == null) {
            log.warn("No appointment payment found for pgOrderId: {}", pgOrderId);
            return;
        }

        // Fetch appointment (with lock)
        ApptEntity appt = apptRepo.findByIdWithLock(apptPayment.getApptId()).orElse(null);
        if (appt == null) {
            log.error("Appointment not found for apptId: {}", apptPayment.getApptId());
            return;
        }

        // Verify webhook signature
        Long facilityId = appt.getFacilityId();
        String webhookSecret = pgConfigHelper.getRazorpayWebhookSecret(facilityId);
        if (!razorpayHelper.verifyWebhookSignature(payload, signature, webhookSecret)) {
            log.error("Webhook signature verification failed for orderId: {}", pgOrderId);
            throw new PaymentGatewayException("Webhook signature verification failed");
        }

        // Idempotency check - skip if already processed
        if (!ApptStatus.TENTATIVE.equals(appt.getStatus()) || !ApptPaymentStatus.PENDING.equals(apptPayment.getStatus())) {
            log.info("Payment already processed for orderId: {}, skipping", pgOrderId);
            return;
        }

        // Fetch staff and patient entities
        PatientEntity patient = patientHelperService.getByFacilityIdAndPatientId(facilityId, appt.getPatientId());
        StaffEntity staff = staffHelperService.getByFacilityIdAndStaffId(facilityId, appt.getDoctorId());

        // Capture payment at Razorpay
        var captureReq = new PGCapturePaymentReq(pgOrderId, pgPaymentId, apptPayment.getTotalAmount());
        pgOrderService.capturePayment(facilityId, captureReq);

        // Update statuses and create meeting
        apptConfirmHelper.markPaymentSuccess(apptPayment, pgPaymentId);
        apptConfirmHelper.markApptConfirmed(appt);
        apptConfirmHelper.createMeetingForAppt(appt, patient, staff);

        // Notify after transaction commits
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptConfirmHelper.notifyApptConfirmed(appt);
            }
        });

        log.info("Successfully processed payment.authorized webhook for orderId: {}", pgOrderId);
    }
    //#endregion
}
