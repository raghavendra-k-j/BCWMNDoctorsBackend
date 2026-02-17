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
import sentia.aryamba.clinic_mgmt.modules.appointments.config.ApptThreadConfig;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMessageData;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptConfirmResultDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.config.ApptThreadConfiguration;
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
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptConfirmationHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.notification.models.Channel;
import sentia.aryamba.clinic_mgmt.modules.notification.senders.EmailSender;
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

    @Qualifier(ApptThreadConfig.APPT_POST_CANCEL_PAYMENT_ACCEPTED_EXECUTOR)
    private final ExecutorService apptPostCancelPaymentAcceptedExecutor;

    @Qualifier(ApptThreadConfig.APPT_REFUND_EXECUTOR)
    private final ExecutorService apptRefundExecutor;

    private final ApptRefundExecutorService apptRefundExecutorService;

    private final ApptConfigHelper apptConfigHelper;
    private final NotificationMessageHandler notificationMessageHandler;
    private final DateTimeUtils dateTimeUtils;
    private final EmailSender emailSender;
    private final ApptNotificationDtoMapper notificationDtoMapper;
    private final ApptMessageDataMapper apptMessageDataMapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.READ_COMMITTED)
    public void accept(@NotNull Long apptId)
            throws PaymentAlreadyAcceptedException,
            NoSuccessfulPaymentException,
            RefundExistsBeforeAcceptException,
            PaymentUnknowException, FreeApptException {

        LocalDateTime now = LocalDateTime.now();

        // Fetch appointment entity
        ApptEntity apptEntity = apptRepo.findById(apptId)
                .orElseThrow(() -> {
                    String errorMessage = String.format("No appointment found for id %d", apptId);
                    var ex = new DataIntegrityException(errorMessage);
                    ex.addDataItem("apptId", apptId);
                    ex.setSeverity(Severity.CRITICAL);
                    return ex;
                });

        // Make sure appointment is not marked as free
        if (Boolean.TRUE.equals(apptEntity.getIsFreeAppointment())) {
            String errorMessage = String.format("Appointment %d is marked as free, no payment to accept", apptEntity.getApptId());
            throw new FreeApptException(errorMessage);
        }

        // Fetch appointment payment entity
        ApptPaymentEntity apptPayment = apptPaymentRepo.findById(apptEntity.getApptPaymentId())
                .orElseThrow(() -> {
                    String errorMessage = String.format("No payment entity found for appointment payment id %d", apptEntity.getApptPaymentId());
                    var ex = new DataIntegrityException(errorMessage);
                    ex.addDataItem("apptPaymentId", apptEntity.getApptPaymentId());
                    ex.addDataItem("apptId", apptEntity.getApptId());
                    ex.setSeverity(Severity.CRITICAL);
                    return ex;
                });

        Long facilityId = apptEntity.getFacilityId();

        apptHelper.lockApptLifecycle(apptId);
        entityManager.refresh(apptEntity);
        entityManager.refresh(apptPayment);

        // Validate appointment status
        validateApptStatus(apptEntity);

        // Fetch and validate payment
        PgPayment pgPayment = fetchAndValidateSuccessfulPayment(facilityId, apptPayment);

        // Process based on status
        AcceptPaymentResult result = processPaymentByStatus(apptEntity.getStatus(), facilityId, pgPayment);
        if (result instanceof AcceptPaymentSuccessResult) {
            handleConfirmation(apptEntity, apptPayment, (AcceptPaymentSuccessResult) result, now);
            return;
        } else if (result instanceof AcceptPaymentPostCancelStateResult) {
            handlePostCancelState(apptEntity, apptPayment, (AcceptPaymentPostCancelStateResult) result, now);
            return;
        }
        throw new PaymentUnknowException("Unhandled AcceptPaymentResult type");
    }

    private void handlePostCancelState(
            ApptEntity appt,
            ApptPaymentEntity apptPayment,
            AcceptPaymentPostCancelStateResult result,
            LocalDateTime now
    ) {
        var status = result.getStatus();
        if (AcceptPaymentPostCancelStateResult.Status.APPROVED.equals(status)) {
            // Update the appointment payment to reflect the approved payment
            postCancelPaymentAcceptService.updateApprovedStatus(appt.getApptId());
        } else if (AcceptPaymentPostCancelStateResult.Status.RECEIVED.equals(status)) {
            // Create refund record
            Long refundId = postCancelPaymentAcceptService.createRefund(appt.getApptId());
            // Register post-commit callback
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            apptPostCancelPaymentAcceptedExecutor.submit(() -> {
                                log.debug("Payment accepted after cancellation: {}", appt.getApptId());
                            });

                            // Schedule async refund execution
                            apptRefundExecutor.submit(() -> {
                                try {
                                    apptRefundExecutorService.executeRefund(refundId);
                                } catch (Exception e) {
                                    log.error("Async refund execution failed for refundId: {}", refundId, e);
                                }
                            });
                        }
                    }
            );
        }
    }

    /**
     * Code Review: COMPLETED
     * TODO: Implement post confirmation notifications and other logic
     */
    private void handleConfirmation(ApptEntity apptEntity, ApptPaymentEntity apptPayment, AcceptPaymentSuccessResult result, LocalDateTime now) {
        Long facilityId = apptEntity.getFacilityId();
        DoctorSlotEntity slot = bookingHelper.fetchAndAssertSlotByFacilityIdAndSlotId(facilityId, apptEntity.getSlotId());
        StaffEntity staff = staffHelperService.getByFacilityIdAndStaffId(facilityId, apptEntity.getDoctorId());
        DoctorEntity doctor = staffHelperService.requireDoctorEntityDoctor(staff);
        PatientEntity patient = patientHelperService.getByFacilityIdAndPatientId(facilityId, apptEntity.getPatientId());

        // Persist confirmation
        ApptConfirmResultDto apptConfirmResultDto = confirmationHelper.persistPaidConfirmation(
                apptEntity, apptPayment, slot,
                staff, patient, now,
                apptPayment.getPgOrderId(), result.getPgPaymentId(), result.getPgFee(),
                null, null);

        // Register post-commit callback
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        apptNotificationExecutor.submit(() -> {
                            // Build Base Appointment Notification DTO
                            ApptBaseNotificationDto baseNotificationDto = notificationDtoMapper.buildBaseDto(apptEntity, patient, staff, doctor, apptConfirmResultDto.getApptMeetingDto());

                            // Send email notification if applicable
                            sendEmailNotificationIfApplicable(patient, baseNotificationDto);


                            StaffEntity doctor = staffHelperService.getByFacilityIdAndStaffId(facilityId, apptEntity.getDoctorId());
                            PatientEntity patient = patientHelperService.getByFacilityIdAndPatientId(facilityId, apptEntity.getPatientId());

                            /*//todo check for not null/empty - create one mtd
                            ApptMessageData apptMessageData = new ApptMessageData();
                            apptMessageData.setPatientName(patient.getName());
                            apptMessageData.setPatientPhone(patient.getPhone());
                            apptMessageData.setPatientWhatsappPhoneno(patient.getWhatsappNo());
                            apptMessageData.setDoctorName(staff.getFirstName()); //recheck full or firstname
                            apptMessageData.setApptDate(dateTimeUtils.fmtDate(apptEntity.getApptDate()));
                            apptMessageData.setApptTime(dateTimeUtils.fmtTime(slot.getStartsAt()));*/


                            if (apptEntity.getStatus().equals(ApptStatus.CONFIRMED)) {
                                //sendEmail(eventDto);
                                ApptMessageData apptMessageData = apptMessageDataMapper.bookingConfirmation(apptEntity, patient, doctor);
                                // Build notification DTO
                                DoctorEntity doctorEntity = staffHelperService.requireDoctorEntityDoctor(staff);
                                var notificationDto = notificationDtoMapper.buildBaseDto(
                                        apptEntity, patient, staff, doctorEntity, null);

                                // Add payment transaction ID if available
                                if (apptPayment.getPgPaymentId() != null) {
                                    notificationDto.setPaymentTransactionId(apptPayment.getPgPaymentId());
                                }

                                // Send email


                                notificationMessageHandler.triggerNotification(apptMessageData, NotificationUseCase.AppointmentBookingConfirmationPatient, patient.getPhone(), patient.getWhatsappNo());
                            }

                            log.debug("Appointment confirmed for appointment ID: {}", apptEntity.getApptId());
                        });
                    }
                }
        );
    }

    /**
     * Send email notification if enabled and patient has email
     * Code Review: COMPLETED
     */
    private void sendEmailNotificationIfApplicable(PatientEntity patient, ApptBaseNotificationDto baseNotificationDto) {
        var channels = apptConfigHelper.getConfirmNotificationChannels(patient.getFacilityId());
        if (StringUtils.isNotBlank(patient.getEmail()) && channels.contains(Channel.EMAIL)) {
            emailSender.sendEmailFromTemplate(patient.getEmail(), ApptTemplateKeys.EMAIl_APPT_CONFIRMED_PATIENT, baseNotificationDto);
        }
    }

    /**
     * Validates the appointment status before accepting payment.
     * Throws {@link PaymentAlreadyAcceptedException} if payment has already been accepted.
     * Code Review: COMPLETED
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
        var ex = new DataIntegrityException(errorMessage);
        ex.addDataItem("apptId", appt.getApptId());
        ex.addDataItem("apptStatus", appt.getStatus());
        ex.setSeverity(Severity.CRITICAL);
        throw ex;
    }

    /**
     * Fetches and validates the payment associated with the appointment payment entity.
     * Throws {@link NoSuccessfulPaymentException} if no successful payment is found.
     * Code Review: COMPLETED
     */
    private PgPayment fetchAndValidateSuccessfulPayment(Long facilityId, ApptPaymentEntity apptPayment)
            throws NoSuccessfulPaymentException {
        PgOrderDetails pgOrderDetails = pgOrderService.getOrderDetails(facilityId, apptPayment.getPgOrderId());

        PgPayment pgPayment = pgOrderDetails.getSuccessfulPayment();
        if (pgPayment == null) {
            String errorMessage = String.format("No successful payment found for order %s", apptPayment.getPgOrderId());
            throw new NoSuccessfulPaymentException(errorMessage);
        }

        // If order IDs do not match, raise data integrity exception
        if (!pgPayment.getPgOrderId().equals(apptPayment.getPgOrderId())) {
            var ex = new DataIntegrityException("Payment order ID mismatch");
            ex.addDataItem("expectedPgOrderId", apptPayment.getPgOrderId());
            ex.addDataItem("actualPgOrderId", pgPayment.getPgOrderId());
            ex.setSeverity(Severity.CRITICAL);
            throw ex;
        }

        return pgPayment;
    }

    /**
     * Processes the payment based on the appointment status.
     * Code Review: COMPLETED
     */
    private AcceptPaymentResult processPaymentByStatus(ApptStatus status, Long facilityId, PgPayment pgPayment)
            throws RefundExistsBeforeAcceptException, PaymentUnknowException {

        if (ApptStatus.TENTATIVE.equals(status)) {
            PgPayment capturedPayment = captureService.captureForTentativeAppt(facilityId, pgPayment);
            return buildAcceptPaymentResult(capturedPayment);
        }

        // Handle cancelled appointment
        return buildPostCancelResult(pgPayment);
    }

    /**
     * Builds the post-cancel result for the accept payment operation.
     * Code Review: COMPLETED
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

    /**
     * Builds the success result for the accept payment operation.
     * Code Review: COMPLETED
     */
    private AcceptPaymentSuccessResult buildAcceptPaymentResult(PgPayment pgPayment) {
        var result = new AcceptPaymentSuccessResult();
        result.setPgPaymentId(pgPayment.getPgPaymentId());
        result.setPgFee(pgPayment.getFee());
        return result;
    }
}
