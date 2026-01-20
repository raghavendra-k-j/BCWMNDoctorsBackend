package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptAcceptPaymentReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptAcceptPaymentWebhookReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptConfirmResultDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptConfirmationHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.core.PgException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgOrder;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgOrderDetails;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgPayment;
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

    @Transactional(propagation = Propagation.MANDATORY)
    public ApptConfirmResultDto acceptPayment(
            @NotNull ApptEntity apptEntity,
            @NotNull ApptPaymentEntity apptPaymentEntity,
            @NotNull DoctorSlotEntity doctorSlotEntity,
            @NotNull LocalDateTime now,
            UserType actorType,
            Long actorId
    ) {
        // Capture payment at PG
        PgOrderDetails pgOrderDetails = capturePaymentFromPg(apptEntity, apptPaymentEntity);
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

    private PgOrderDetails capturePaymentFromPg(ApptEntity apptEntity, ApptPaymentEntity apptPaymentEntity) {
        try {
            pgOrderService.capturePayment(apptEntity.getFacilityId(), apptPaymentEntity.getPgOrderId(), apptPaymentEntity.getPgPaymentId(), apptPaymentEntity.getTotalAmount());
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


    @Transactional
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
                now, null, null
        );
    }


    public void acceptPaymentFromWebhook(@NotNull ApptAcceptPaymentWebhookReq req) {



        Long facilityId = apptPaymentRepo.findFacilityIdByPgOrderId("");
        ApptPaymentEntity apptPaymentEntity = apptPaymentRepo.findBy
        boolean signatureValid = pgOrderService.verifyWebhookSignature(
                req.getFacilityId(),
                req.getPayload(),
                req.getSignature()
        );
    }


}
