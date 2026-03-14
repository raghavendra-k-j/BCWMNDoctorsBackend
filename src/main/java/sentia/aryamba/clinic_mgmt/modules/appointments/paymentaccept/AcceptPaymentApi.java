package sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept;

import jakarta.persistence.EntityManager;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.modules.appointments.config.ApptThreadConfiguration;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptConfirmResultDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptMeetingDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptBaseNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.services.ApptNotificationDtoMapper;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.exceptions.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.models.AcceptPaymentPostCancelStateResult;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.models.AcceptPaymentResult;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.models.AcceptPaymentSuccessResult;
import sentia.aryamba.clinic_mgmt.modules.appointments.refund.services.ApptRefundExecutorService;
import sentia.aryamba.clinic_mgmt.modules.appointments.refund.services.PostCancelPaymentAcceptService;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.AppSlotBookingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptConfirmationHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptHelper;
import sentia.aryamba.clinic_mgmt.modules.notification.config.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationRecipient;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationSender;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationMessageHandler;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgOrderDetails;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgPayment;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgOrderService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;

/**
 * Service for accepting payments for appointments.
 * Handles payment capture, confirmation, and post-cancel payment states.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class AcceptPaymentApi {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final EntityManager entityManager;
    private final ApptHelper apptHelper;
    private final PgOrderService pgOrderService;
    private final PaymentCaptureService captureService;
    private final ApptConfirmationHelper confirmationHelper;
    private final AppSlotBookingHelper bookingHelper;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final PostCancelPaymentAcceptService postCancelPaymentAcceptService;

    @Qualifier(ApptThreadConfiguration.APPT_NOTIFICATION_EXECUTOR)
    private final ExecutorService apptNotificationExecutor;

    @Qualifier(ApptThreadConfiguration.APPT_REFUND_EXECUTOR)
    private final ExecutorService apptRefundExecutor;

    private final ApptRefundExecutorService apptRefundExecutorService;

    private final NotificationMessageHandler notificationMessageHandler;
    private final NotificationSender notificationSender;
    private final ApptNotificationDtoMapper notificationDtoMapper;
    private final ApptMessageDataMapper apptMessageDataMapper;


    //#region Main Entry Point

    /**
     * Main entry point for accepting payment for an appointment.
     * Fetches entities, validates status and payment, processes the payment,
     * and handles confirmation or post-cancel state accordingly.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.READ_COMMITTED)
    public void accept(@NotNull Long apptId) throws PaymentAlreadyAcceptedException, NoSuccessfulPaymentException, RefundExistsBeforeAcceptException, PaymentUnknowException, FreeApptException {

        LocalDateTime now = LocalDateTime.now();

        // Fetch appointment and payment entities
        AppointmentPaymentEntities entities = fetchAppointmentAndPaymentEntities(apptId);
        ApptEntity apptEntity = entities.apptEntity();
        ApptPaymentEntity apptPayment = entities.apptPayment();
        Long facilityId = apptEntity.getFacilityId();

        // Lock lifecycle and refresh entities
        apptHelper.lockApptLifecycle(apptId);
        entityManager.refresh(apptEntity);
        entityManager.refresh(apptPayment);

        // Validate appointment status
        validateApptStatus(apptEntity);

        // Fetch and validate payment
        PgPayment pgPayment = fetchAndValidateSuccessfulPayment(facilityId, apptPayment);

        // Process payment result
        handlePaymentResult(apptEntity, apptPayment, facilityId, pgPayment, now);
    }

    //#endregion


    //#region Entity Fetching

    /**
     * Fetches appointment and payment entities for the given appointment ID.
     * Validates that the appointment is not marked as free.
     */
    private AppointmentPaymentEntities fetchAppointmentAndPaymentEntities(Long apptId) throws FreeApptException {
        // Fetch appointment entity
        ApptEntity apptEntity = apptRepo.findById(apptId).orElseThrow(() -> {
            String errorMessage = String.format("No appointment found for id %d", apptId);
            DataIntegrityException exception = new DataIntegrityException(errorMessage);
            exception.addDataItem("apptId", apptId);
            exception.setSeverity(Severity.CRITICAL);
            return exception;
        });

        // Make sure appointment is not marked as free
        if (Boolean.TRUE.equals(apptEntity.getIsFreeAppointment())) {
            String errorMessage = String.format("Appointment %d is marked as free, no payment to accept", apptEntity.getApptId());
            throw new FreeApptException(errorMessage);
        }

        // Fetch appointment payment entity
        ApptPaymentEntity apptPayment = apptPaymentRepo.findById(apptEntity.getApptPaymentId()).orElseThrow(() -> {
            String errorMessage = String.format("No payment entity found for appointment payment id %d", apptEntity.getApptPaymentId());
            DataIntegrityException exception = new DataIntegrityException(errorMessage);
            exception.addDataItem("apptPaymentId", apptEntity.getApptPaymentId());
            exception.addDataItem("apptId", apptEntity.getApptId());
            exception.setSeverity(Severity.CRITICAL);
            return exception;
        });

        return new AppointmentPaymentEntities(apptEntity, apptPayment);
    }

    /**
     * Fetches all entities required for confirmation processing.
     */
    private ConfirmationRelatedEntities fetchConfirmationRelatedEntities(ApptEntity apptEntity, Long facilityId) {
        DoctorSlotEntity slot = bookingHelper.fetchAndAssertSlotByFacilityIdAndSlotId(facilityId, apptEntity.getSlotId());
        StaffEntity staff = staffHelperService.getByFacilityIdAndStaffId(facilityId, apptEntity.getDoctorId());
        DoctorEntity doctor = staffHelperService.requireDoctorEntityDoctor(staff);
        PatientEntity patient = patientHelperService.getByFacilityIdAndPatientId(facilityId, apptEntity.getPatientId());
        return new ConfirmationRelatedEntities(slot, staff, doctor, patient);
    }

    //#endregion


    //#region Validation Helpers

    /**
     * Validates the appointment status before accepting payment.
     * Throws exception if payment has already been accepted or status is invalid.
     */
    private void validateApptStatus(ApptEntity appt) throws PaymentAlreadyAcceptedException {
        if (ApptStatus.CONFIRMED.equals(appt.getStatus()) || ApptStatus.COMPLETED.equals(appt.getStatus())) {
            String errorMessage = String.format("Payment already accepted for appointment %d (status: %s)", appt.getApptId(), appt.getStatus());
            throw new PaymentAlreadyAcceptedException(errorMessage);
        }
        if (ApptStatus.TENTATIVE.equals(appt.getStatus()) || ApptStatus.CANCELLED.equals(appt.getStatus())) {
            return; // valid states
        }
        String errorMessage = String.format("Invalid appointment state %s for payment acceptance", appt.getStatus());
        DataIntegrityException exception = new DataIntegrityException(errorMessage);
        exception.addDataItem("apptId", appt.getApptId());
        exception.addDataItem("apptStatus", appt.getStatus());
        exception.setSeverity(Severity.CRITICAL);
        throw exception;
    }

    /**
     * Fetches and validates the payment from payment gateway.
     * Throws exception if no successful payment is found or order IDs mismatch.
     */
    private PgPayment fetchAndValidateSuccessfulPayment(Long facilityId, ApptPaymentEntity apptPayment) throws NoSuccessfulPaymentException {
        PgOrderDetails pgOrderDetails = pgOrderService.getOrderDetails(facilityId, apptPayment.getPgOrderId());

        PgPayment pgPayment = pgOrderDetails.getSuccessfulPayment();
        if (pgPayment == null) {
            String errorMessage = String.format("No successful payment found for order %s", apptPayment.getPgOrderId());
            throw new NoSuccessfulPaymentException(errorMessage);
        }

        // If order IDs do not match, raise data integrity exception
        if (!pgPayment.getPgOrderId().equals(apptPayment.getPgOrderId())) {
            DataIntegrityException exception = new DataIntegrityException("Payment order ID mismatch");
            exception.addDataItem("expectedPgOrderId", apptPayment.getPgOrderId());
            exception.addDataItem("actualPgOrderId", pgPayment.getPgOrderId());
            exception.setSeverity(Severity.CRITICAL);
            throw exception;
        }

        return pgPayment;
    }

    //#endregion


    //#region Payment Processing

    /**
     * Handles the payment result by delegating to the appropriate handler based on result type.
     */
    private void handlePaymentResult(ApptEntity apptEntity, ApptPaymentEntity apptPayment, Long facilityId, PgPayment pgPayment, LocalDateTime now) throws RefundExistsBeforeAcceptException, PaymentUnknowException {
        AcceptPaymentResult acceptPaymentResult = processPaymentByStatus(apptEntity.getStatus(), facilityId, pgPayment);
        if (acceptPaymentResult instanceof AcceptPaymentSuccessResult successResult) {
            handleConfirmation(apptEntity, apptPayment, successResult, now);
        } else if (acceptPaymentResult instanceof AcceptPaymentPostCancelStateResult postCancelResult) {
            handlePostCancelState(apptEntity, apptPayment, postCancelResult, now);
        } else {
            throw new PaymentUnknowException("Unhandled AcceptPaymentResult type");
        }
    }

    /**
     * Processes the payment based on the appointment status.
     * Captures payment for tentative appointments or handles post-cancel state.
     */
    private AcceptPaymentResult processPaymentByStatus(ApptStatus status, Long facilityId, PgPayment pgPayment) throws RefundExistsBeforeAcceptException, PaymentUnknowException {

        if (ApptStatus.TENTATIVE.equals(status)) {
            PgPayment capturedPayment = captureService.captureForTentativeAppt(facilityId, pgPayment);
            return buildAcceptPaymentResult(capturedPayment);
        }

        // Handle cancelled appointment
        return buildPostCancelResult(pgPayment);
    }

    /**
     * Handles appointment confirmation after successful payment acceptance.
     * Fetches related entities, persists confirmation details, and schedules notifications.
     */
    private void handleConfirmation(ApptEntity apptEntity, ApptPaymentEntity apptPayment, AcceptPaymentSuccessResult result, LocalDateTime now) {
        Long facilityId = apptEntity.getFacilityId();

        // Fetch confirmation-related entities
        ConfirmationRelatedEntities entities = fetchConfirmationRelatedEntities(apptEntity, facilityId);

        // Persist confirmation
        ApptConfirmResultDto apptConfirmResultDto = confirmationHelper.persistPaidConfirmation(
                apptEntity, apptPayment, entities.slot(),
                entities.staff(), entities.patient(), now,
                apptPayment.getPgOrderId(), result.getPgPaymentId(), result.getPgFee(),
                result.getPaidAt(),
                null, null);

        // Build event dto with all fetched data
        PaymentConfirmedEventDto eventDto = new PaymentConfirmedEventDto(
                entities.staff(), entities.doctor(), entities.patient(),
                apptEntity, apptPayment, apptConfirmResultDto.getApptMeetingDto());

        // Schedule confirmation notification after commit
        scheduleConfirmationNotification(eventDto);
    }

    /**
     * Handles payment state after appointment cancellation.
     * Updates payment status or initiates refund based on payment state.
     */
    private void handlePostCancelState(ApptEntity appt, ApptPaymentEntity apptPayment, AcceptPaymentPostCancelStateResult result, LocalDateTime now) {
        AcceptPaymentPostCancelStateResult.Status status = result.getStatus();
        if (AcceptPaymentPostCancelStateResult.Status.APPROVED.equals(status)) {
            // Update the appointment payment to reflect the approved payment
            postCancelPaymentAcceptService.updateApprovedStatus(appt.getApptId());
        } else if (AcceptPaymentPostCancelStateResult.Status.RECEIVED.equals(status)) {
            // Create refund record
            Long refundId = postCancelPaymentAcceptService.createRefund(appt.getApptId());
            // Register post-commit callback
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    // Schedule async refund execution
                    apptRefundExecutor.submit(() -> {
                        try {
                            apptRefundExecutorService.executeRefund(refundId);
                        } catch (Exception e) {
                            log.error("Async refund execution failed for refundId: {}", refundId, e);
                        }
                    });
                }
            });
        }
    }

    /**
     * Builds the success result for the accept payment operation.
     * Returns result containing payment ID, fee amount, and payment date.
     */
    private AcceptPaymentSuccessResult buildAcceptPaymentResult(PgPayment pgPayment) {
        AcceptPaymentSuccessResult result = new AcceptPaymentSuccessResult();
        result.setPgPaymentId(pgPayment.getPgPaymentId());
        result.setPgFee(pgPayment.getFee());
        result.setPaidAt(pgPayment.getPaidAt());
        return result;
    }

    /**
     * Builds the post-cancel result for the accept payment operation.
     * Returns RECEIVED status for captured payments or APPROVED for authorized payments.
     */
    private AcceptPaymentResult buildPostCancelResult(PgPayment pgPayment) throws PaymentUnknowException {
        if (pgPayment.isCaptured()) {
            return new AcceptPaymentPostCancelStateResult(AcceptPaymentPostCancelStateResult.Status.RECEIVED, pgPayment);
        }
        if (PgPaymentStatus.AUTHORIZED.equals(pgPayment.getStatus())) {
            return new AcceptPaymentPostCancelStateResult(AcceptPaymentPostCancelStateResult.Status.APPROVED, pgPayment);
        }
        String errorMessage = String.format("Unexpected payment state for cancelled appointment: id=%s, status=%s, captured=%s", pgPayment.getPgPaymentId(), pgPayment.getStatus(), false);
        throw new PaymentUnknowException(errorMessage);
    }

    //#endregion


    //#region Post-Commit Event Handling

    /**
     * Schedules booking confirmation notification to be sent after transaction commit.
     */
    private void scheduleConfirmationNotification(PaymentConfirmedEventDto eventDto) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptNotificationExecutor.submit(() -> {
                    sendConfirmationEmail(eventDto);
                    sendConfirmationSmsAndWhatsapp(eventDto);
                    log.debug("Appointment confirmed for appointment ID: {}", eventDto.apptEntity.getApptId());
                });
            }
        });
    }

    /**
     * Sends booking confirmation email notification.
     */
    private void sendConfirmationEmail(PaymentConfirmedEventDto eventDto) {
        var patient = eventDto.patientEntity;
        var staff = eventDto.staffEntity;
        var doctor = eventDto.doctorEntity;

        // Build base notification DTO for email
        ApptBaseNotificationDto baseNotificationDto = notificationDtoMapper.buildBaseDto(
                eventDto.apptEntity, patient, staff, doctor,
                eventDto.apptMeetingDto, eventDto.apptPaymentEntity);

        // Send Email notification via NotificationSender
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail(patient.getEmail());
        notificationSender.sendNotification(MessageTemplateKeys.APPT_CONFIRMED_PATIENT, recipient, baseNotificationDto);
    }

    /**
     * Sends booking confirmation SMS and WhatsApp notifications.
     * Only sends if patient has phone or whatsapp number.
     */
    private void sendConfirmationSmsAndWhatsapp(PaymentConfirmedEventDto eventDto) {
        var patient = eventDto.patientEntity;
        var staff = eventDto.staffEntity;

        // Send SMS/WhatsApp notification if patient has phone or whatsapp
        if (StringUtils.isNotBlank(patient.getPhone()) || StringUtils.isNotBlank(patient.getWhatsappNo())) {
            ApptMessageData apptMessageData = apptMessageDataMapper.bookingConfirmation(
                    eventDto.apptEntity, patient, staff);
            notificationMessageHandler.triggerNotification(
                    apptMessageData, NotificationUseCase.AppointmentBookingConfirmationPatient,
                    patient.getPhone(), patient.getWhatsappNo());
        }
    }

    //#endregion


    //#region Inner Records

    /**
     * Record to hold appointment and payment entities together.
     */
    private record AppointmentPaymentEntities(ApptEntity apptEntity, ApptPaymentEntity apptPayment) {
    }

    /**
     * Record to hold confirmation-related entities.
     */
    private record ConfirmationRelatedEntities(DoctorSlotEntity slot, StaffEntity staff, DoctorEntity doctor,
                                               PatientEntity patient) {
    }

    /**
     * Context record containing all entities needed for payment confirmation notification.
     */
    private record PaymentConfirmedEventDto(StaffEntity staffEntity, DoctorEntity doctorEntity,
                                            PatientEntity patientEntity, ApptEntity apptEntity,
                                            ApptPaymentEntity apptPaymentEntity, ApptMeetingDto apptMeetingDto) {
    }

    //#endregion
}
