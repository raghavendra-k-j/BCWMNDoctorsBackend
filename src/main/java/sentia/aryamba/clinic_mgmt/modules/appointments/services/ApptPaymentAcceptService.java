package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptAcceptPaymentReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptConfirmResultDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptConfirmationHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.core.PgException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.*;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgOrderService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Service class for accepting the payments related to appointments.
 */
@Service
@Validated
@RequiredArgsConstructor
public class ApptPaymentAcceptService {

    private final PgOrderService pgOrderService;
    private final ApptConfirmationHelper apptConfirmationHelper;
    private final AppSlotBookingHelper slotBookingHelper;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final ApptNotificationSender apptNotificationSender;

    @Transactional(propagation = Propagation.MANDATORY)
    public ApptConfirmResultDto acceptPayment(
            @NotNull ApptEntity apptEntity,
            @NotNull ApptPaymentEntity apptPaymentEntity,
            @NotNull DoctorSlotEntity doctorSlotEntity,
            @NotNull LocalDateTime now,
            String pgPaymentId,
            UserType actorType,
            Long actorId
    ) {
        // Capture payment at PG
        PgOrderDetails pgOrderDetails = capturePaymentFromPg(apptEntity, apptPaymentEntity, pgPaymentId);
        StaffEntity staffEntity = staffHelperService.getStaffByIdOrThrowDataIntegrityException(apptEntity.getDoctorId());
        PatientEntity patientEntity = patientHelperService.getPatientByIdOrThrowDataIntegrityException(apptEntity.getPatientId());

        PgOrder pgOrder = pgOrderDetails.getOrder();
        PgPayment pgPayment = pgOrderDetails.getSuccessfulPayment();

        // Persist confirmed appointment
        return apptConfirmationHelper.persistPaidConfirmation(
                apptEntity, apptPaymentEntity, doctorSlotEntity,
                staffEntity, patientEntity,
                now, pgOrder, pgPayment, actorType, actorId
        );
    }

    private PgOrderDetails capturePaymentFromPg(ApptEntity apptEntity, ApptPaymentEntity apptPaymentEntity, String pgPaymentId) {
        try {
            pgOrderService.capturePayment(apptEntity.getFacilityId(), apptPaymentEntity.getPgOrderId(), pgPaymentId, apptPaymentEntity.getTotalAmount());
            return pgOrderService.getOrderDetails(apptEntity.getFacilityId(), apptPaymentEntity.getPgOrderId());
        } catch (PgException e) {
            // Handle Capture Failure
            if (Objects.equals(PgException.PG_PAYMENT_CAPTURE_FAILED, e.getErrorCode())) {
                // TODO: Implement reconciliation or alerting mechanism for failed payment capture
                throw e;
            }
            throw e;
        }
    }


    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void acceptPaymentFromClient(@NotNull ApptAcceptPaymentReq req) {
        // Find Facility ID from PG Order ID
        Long facilityId = apptPaymentRepo.findFacilityIdByPgOrderId(req.getPgOrderId()).orElse(null);

        // Verify Signature
        boolean signatureValid = pgOrderService.verifyPaymentSignature(facilityId, req.getPgOrderId(), req.getPgPaymentId(), req.getPgSignature());
        if (!signatureValid) {
            // Handle invalid signature
            //TODO: Return proper error response
            throw new IllegalArgumentException("Invalid payment signature");
        }

        // Fetch ApptEntity
        ApptEntity apptEntity = apptRepo.findByIdForExclusiveWrite(req.getApptId()).orElse(null);
        if (apptEntity == null) {
            //TODO: Return proper error response
            throw new IllegalArgumentException("Appointment not found");
        }
        if (Boolean.TRUE.equals(apptEntity.getIsFreeAppointment())) {
            // TODO: Return proper error response
            throw new IllegalArgumentException("Appointment is marked as free, payment acceptance not applicable");
        }

        ApptStatus apptStatus = apptEntity.getStatus();


        if (ApptStatus.CANCELLED.equals(apptStatus)) {
            // TODO: Return proper error response
            throw new IllegalArgumentException("Cannot accept payment for a cancelled appointment");
        } else if (ApptStatus.CONFIRMED.equals(apptStatus) || ApptStatus.COMPLETED.equals(apptStatus)) {
            // TODO: Return proper error response
            throw new IllegalArgumentException("Payment already accepted for this appointment");
        }

        // The remaining status must be TENTATIVE
        if (!ApptStatus.TENTATIVE.equals(apptStatus)) {
            // TODO: Return proper error response
            throw new IllegalArgumentException("Appointment is not in a state to accept payment");
        }

        // Fetch ApptPaymentEntity
        ApptPaymentEntity apptPaymentEntity = apptPaymentRepo.findByApptIdForExclusiveWrite(req.getApptId()).orElse(null);
        if (apptPaymentEntity == null) {
            // TODO: Return proper error response
            throw new IllegalArgumentException("Appointment payment record not found");
        }

        // Fetch DoctorSlotEntity with LOCK
        DoctorSlotEntity doctorSlotEntity = doctorSlotRepo.findBySlotIdForExclusiveWrite(apptEntity.getSlotId()).orElse(null);
        if (doctorSlotEntity == null) {
            // TODO: Return proper error response
            throw new IllegalArgumentException("Doctor slot not found for the appointment");
        }

        LocalDateTime now = LocalDateTime.now();

        // Accept Payment and Confirm Appointment
        ApptConfirmResultDto confirmResultDto = acceptPayment(
                apptEntity, apptPaymentEntity, doctorSlotEntity,
                now, req.getPgPaymentId(), null, null
        );

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptNotificationSender.sendConfirmedNotification(apptEntity.getApptId());
            }
        });
    }


    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void acceptPaymentFromWebhook(@NotBlank String rawJsonPayload, @NotNull PgWebhookEvent pgWebhookEvent, @NotBlank String signature) {
        VerifyPgWebhookResult verifiedResult = verifyRequestAndGetPgPayment(rawJsonPayload, pgWebhookEvent, signature);

        Long facilityId = verifiedResult.facilityId();
        Long apptId = verifiedResult.apptId();
        PgPayment pgPayment = verifiedResult.pgPayment();

        // Fetch ApptEntity(LOCK STEP: 1)
        ApptEntity apptEntity = apptRepo.findByIdForExclusiveWrite(apptId).orElse(null);
        if (apptEntity == null) {
            throw new IllegalArgumentException("Appointment not found for ID: " + apptId);
        }

        // Fetch ApptPaymentEntity(LOCK STEP: 2)
        ApptPaymentEntity apptPaymentEntity = apptPaymentRepo.findByApptIdForExclusiveWrite(apptId).orElse(null);
        if (apptPaymentEntity == null) {
            throw new IllegalArgumentException("Appointment payment record not found for Appointment ID: " + apptId);
        }

        // Fetch DoctorSlotEntity(LOCK STEP: 3)
        DoctorSlotEntity doctorSlotEntity = doctorSlotRepo.findBySlotIdForExclusiveWrite(apptEntity.getSlotId()).orElse(null);
        if (doctorSlotEntity == null) {
            throw new IllegalArgumentException("Doctor slot not found for the appointment ID: " + apptId);
        }

        LocalDateTime now = LocalDateTime.now();

        // Accept Payment and Confirm Appointment
        ApptConfirmResultDto confirmResultDto = acceptPayment(
                apptEntity, apptPaymentEntity, doctorSlotEntity,
                now, pgPayment.getPgPaymentId(), null, null
        );
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptNotificationSender.sendConfirmedNotification(apptEntity.getApptId());
            }
        });
    }

    /**
     * Verifies the PG webhook request and extracts {@link VerifyPgWebhookResult}
     * Code Review: COMPLETED
     */
    private VerifyPgWebhookResult verifyRequestAndGetPgPayment(String rawJsonPayload, PgWebhookEvent pgWebhookEvent, String signature) {
        // Make sure it's a PAYMENT_AUTHORIZED event
        if (!PGEventType.PAYMENT_AUTHORIZED.equals(pgWebhookEvent.getEventType())) {
            throw new IllegalArgumentException("Invalid webhook event type for payment acceptance");
        }

        // Extract PG Payment
        PgPayment pgPayment = pgWebhookEvent.getPayment();
        if (pgPayment == null) {
            throw new IllegalArgumentException("Payment details missing in webhook event");
        }
        String pgOrderId = StringUtils.trimToNull(pgPayment.getPgOrderId());
        if (pgOrderId == null) {
            throw new IllegalArgumentException("PG Order ID missing in payment details");
        }

        // Find Facility ID from PG Order ID
        Long facilityId = apptPaymentRepo.findFacilityIdByPgOrderId(pgOrderId).orElse(null);
        if (facilityId == null) {
            throw new IllegalArgumentException("Facility ID not found for PG Order ID: " + pgOrderId);
        }

        // Verify Signature
        boolean signatureValid = pgOrderService.verifyWebhookSignature(facilityId, rawJsonPayload, signature);
        if (!signatureValid) {
            throw new IllegalArgumentException("Invalid webhook signature");
        }

        Long apptId = apptPaymentRepo.findApptIdByPgOrderId(pgOrderId).orElse(null);
        if (apptId == null) {
            throw new IllegalArgumentException("Appointment ID not found for PG Order ID: " + pgOrderId);
        }
        return new VerifyPgWebhookResult(facilityId, apptId, pgPayment);
    }

    /**
     * Record DTO for holding results of PG webhook verification.
     * Code Review: COMPLETED
     */
    private record VerifyPgWebhookResult(Long facilityId, Long apptId, PgPayment pgPayment) {
    }

}
