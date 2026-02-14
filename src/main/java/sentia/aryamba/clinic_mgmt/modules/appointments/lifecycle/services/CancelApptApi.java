package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services;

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
import sentia.aryamba.clinic_mgmt.modules.appointments.config.ApptThreadConfig;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.CancelNotAllowedInThisStatusException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.CancelWindowExpiredException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.ApptCancellationWindow;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.RefundCalculation;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.ApptMeetingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCancelledNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.refund.services.ApptRefundExecutorService;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptCancellationRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRefundRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptNotificationSender;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.AppSlotBookingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationMessageHandler;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;

/**
 * API for cancelling the appointment
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class CancelApptApi {

    private final ApptHelper apptHelper;
    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final AuditHelperService auditHelperService;
    private final ApptCancellationHelper cancellationHelper;
    private final ApptMeetingHelper apptMeetingHelper;
    private final AppSlotBookingHelper slotBookingHelper;
    private final ApptCancellationRepo apptCancellationRepo;
    private final ApptRefundRepo apptRefundRepo;
    private final ApptRefundExecutorService apptRefundExecutorService;
    private final StaffHelperService staffHelperService;
    private final FacilityRepo facilityRepo;
    private final BranchRepo branchRepo;
    private final ApptNotificationSender notificationSender;

    @Qualifier(ApptThreadConfig.APPT_REFUND_EXECUTOR)
    private final ExecutorService apptRefundExecutor;

    private final NotificationMessageHandler notificationMessageHandler;
    private final ApptMessageDataMapper apptMessageDataMapper;

    private final PatientHelperService patientHelperService;

    /**
     * Cancel the appointment
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.READ_COMMITTED)
    public ApptDetails cancel(
            @NotNull Long apptId,
            String reason,
            boolean isSystemInitiated,
            UserType actorType, String actorId,
            String errorTitle
    ) throws CancelNotAllowedInThisStatusException, CancelWindowExpiredException {
        // Validate method arguments
        validateCancelMethodArguments(reason, isSystemInitiated, actorType, actorId);

        // Check permissions and lock appointment
        LocalDateTime now = LocalDateTime.now();

        // Lock appointment lifecycle for cancellation
        apptHelper.lockApptLifecycle(apptId);


        // Fetch appointment and payment entities
        ApptEntity appt = apptHelper.fetchAndAssertApptById(apptId, errorTitle);
        ApptStatus apptStatus = appt.getStatus();

        // Validate if cancellation is allowed
        validateCancellationAllowed(
                apptStatus, isSystemInitiated, appt.getFacilityId(), actorType, appt.getStartsAt(), now);

        ApptPaymentEntity apptPayment = null;

        // Fetch payment details if not a free appointment
        boolean isFreeAppt = Boolean.TRUE.equals(appt.getIsFreeAppointment());
        if (!isFreeAppt) {
            // For paid appointments, fetch payment details
            apptPayment = apptHelper.fetchAndAssertApptPaymentByApptId(apptId, errorTitle);
            ApptPaymentStatus apptPaymentStatus = apptPayment.getStatus();
            if (!ApptPaymentStatus.PENDING.equals(apptPaymentStatus) && !ApptPaymentStatus.SUCCESS.equals(apptPaymentStatus)) {
                String message = String.format("Cancellation not allowed for appointment with payment status: %s", apptPaymentStatus);
                throw new IllegalStateException(message);
            }
        }

        // Update appointment status
        updateApptStatusToCancelled(appt, now, actorType, actorId);

        // Fetch doctor slot to release
        DoctorSlotEntity doctorSlotEntity = slotBookingHelper.fetchAndAssertSlotByFacilityIdAndSlotId(
                appt.getFacilityId(), appt.getSlotId());

        // Release booked slot
        slotBookingHelper.releaseSlot(doctorSlotEntity, appt.getApptId(), now, actorType, actorId);

        // Persist ApptPayment if not free appointment
        if (!isFreeAppt) {
            updateApptPaymentToCancelled(apptPayment, now, actorType, actorId);
        }

        // Create Cancellation Entity
        createCancellationEntity(appt, isFreeAppt, apptPayment, reason, isSystemInitiated, actorType, actorId, now);


        // If online consultation, ensure meeting participants are cleared
        if (ConsultationMode.ONLINE.equals(appt.getConsultationMode()) && appt.getMeetingId() != null) {
            // Always clear participant sessions on cancel
            apptMeetingHelper.clearAllParticipantSessions(appt.getMeetingId(), now, actorType, actorId);
            // Only set meeting ended if it was actually started
            if (apptMeetingHelper.isMeetingStarted(appt.getMeetingId())) {
                apptMeetingHelper.setMeetingEnded(appt.getMeetingId(), now, actorType, actorId);
            }
        }


        return null;
    }


    /**
     * Create appointment cancellation entity
     */
    private void createCancellationEntity(
            ApptEntity appt, boolean isFreeAppt,
            ApptPaymentEntity apptPayment,
            String reason,
            boolean isSystemInitiated,
            UserType actorType, String actorId, LocalDateTime now
    ) {
        boolean isPaymentReceived = !isFreeAppt && apptPayment.getIsPaymentReceived();
        RefundCalculation refundCalc = null;
        BigDecimal totalAmount;
        BigDecimal netAmount;
        if (!isFreeAppt) {
            totalAmount = apptPayment.getTotalAmount();
            if (isPaymentReceived) {
                netAmount = apptPayment.getNetAmount();
                refundCalc = cancellationHelper.calculateRefund(
                        appt.getFacilityId(), appt.getStartsAt(), now, totalAmount, netAmount, false
                );
            }
        }
        ApptCancellationEntity entity = new ApptCancellationEntity();
        entity.setApptId(appt.getApptId());
        entity.setCancellationReason(reason);
        entity.setCancelledAt(now);
        entity.setIsSystemInitiated(isSystemInitiated);
        if (actorType != null && actorId != null) {
            entity.setCancelledByUserType(actorType);
            entity.setCancelledBy(actorId);
        } else {
            entity.setCancelledByUserType(null);
            entity.setCancelledBy(null);
        }

        Long refundIdForAsyncExecution = null;

        if (isPaymentReceived) {
            assert refundCalc != null;
            entity.setRefundTier(refundCalc.getRefundTier());
            entity.setRefundPercentage(refundCalc.getRefundPercentage());
            entity.setCalculatedRefundAmount(refundCalc.getCalculatedRefundAmount());
            entity.setRefundAmount(refundCalc.getRefundAmount());

            // Update refundedAmount on ApptPaymentEntity for quick list queries
            apptPayment.setRefundedAmount(refundCalc.getRefundAmount());
            apptPayment.setUpdatedAt(now);
            apptPaymentRepo.save(apptPayment);

            if (refundCalc.getIsBelowMinRefundThreshold()) {
                entity.setRefundStatus(CancellationRefundStatus.INELIGIBLE);
                entity.setIneligibleReason(RefundIneligibleReason.BELOW_MIN_AMOUNT);
            } else {
                entity.setRefundStatus(CancellationRefundStatus.CREATED);
                entity.setIneligibleReason(null);

                // Create ApptRefundEntity for eligible refunds
                ApptRefundEntity refundEntity = ApptRefundEntity.builder()
                        .facilityId(appt.getFacilityId())
                        .apptId(appt.getApptId())
                        .apptPaymentId(apptPayment.getApptPaymentId())
                        .status(ApptRefundStatus.PENDING)
                        .refundTier(refundCalc.getRefundTier())
                        .refundPercentage(refundCalc.getRefundPercentage())
                        .calculatedRefundAmount(refundCalc.getCalculatedRefundAmount())
                        .finalRefundAmount(refundCalc.getRefundAmount())
                        .createdAt(now)
                        .updatedAt(now)
                        .build();
                refundEntity = apptRefundRepo.save(refundEntity);
                refundIdForAsyncExecution = refundEntity.getRefundId();

                // Link refund to cancellation entity
                entity.setApptPgRefundId(refundIdForAsyncExecution);
            }
        }

        // Audit Fields
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        if (actorType != null && actorId != null) {
            entity.setCreatedByUserType(actorType);
            entity.setCreatedBy(actorId);
            entity.setUpdatedByUserType(actorType);
            entity.setUpdatedBy(actorId);
        }

        // Save
        apptCancellationRepo.save(entity);

        // Schedule async refund execution after transaction commits
        if (refundIdForAsyncExecution != null) {
            scheduleRefundExecution(refundIdForAsyncExecution);
        }

        // Another Transaction Commit Listener
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    // Fetch related entities for notification
                    FacilityEntity facility = facilityRepo.findById(appt.getFacilityId()).orElse(null);
                    BranchEntity branch = appt.getBranchId() != null ? branchRepo.findById(appt.getBranchId()).orElse(null) : null;
                    PatientEntity patient = patientHelperService.getByFacilityIdAndPatientId(appt.getFacilityId(), appt.getPatientId());
                    StaffEntity doctor = staffHelperService.fetchAndAssertDoctor(appt.getFacilityId(), appt.getDoctorId(), "Failed to fetch doctor for notification after cancellation");

                    // Build notification DTO
                    if (facility != null && patient != null && doctor != null) {
                        sentia.aryamba.clinic_mgmt.modules.appointments.models.UserContactInfo patientContactInfo =
                            new sentia.aryamba.clinic_mgmt.modules.appointments.models.UserContactInfo(
                                patient.getEmail(),
                                patient.getPhone(),
                                patient.getResolvedWhatsappNo()
                            );

                        String branchAddress = null;
                        String branchPhone = null;
                        if (branch != null) {
                            branchAddress = String.format("%s, %s - %s",
                                branch.getAddressLine1(),
                                branch.getCity(),
                                branch.getPincode());
                            branchPhone = branch.getContactNumber();
                        }

                        ApptCancelledNotificationDto notificationDto = new ApptCancelledNotificationDto(
                            appt.getApptId(),
                            appt.getStartsAt(),
                            appt.getEndsAt(),
                            appt.getHoldExpiresAt(),
                            appt.getIsFreeAppointment(),
                            appt.getTotalAmount(),
                            appt.getConsultationMode(),
                            facility.getFacilityId(),
                            facility.getName(),
                            facility.getContactNumber(),
                            facility.getEmail(),
                            branch != null ? branch.getBranchId() : null,
                            branch != null ? branch.getName() : null,
                            branchAddress,
                            branchPhone,
                            doctor.getStaffId(),
                            doctor.getFirstName() + " " + doctor.getLastName(),
                            doctor.getEmail(),
                            patient.getPatientId(),
                            patient.getName(),
                            patientContactInfo,
                            null, // paymentId - not needed for cancellation notification
                            reason // cancellationReason
                        );

                        // Send email notification
                        notificationSender.sendCancelledNotification(notificationDto);
                    }

                    // Send SMS/WhatsApp notification (legacy)
                    ApptMessageData apptMessageData = apptMessageDataMapper.cancelAppointment(appt, patient, doctor);
                    notificationMessageHandler.triggerNotification(apptMessageData, NotificationUseCase.AppointmentCancelledDoctor, patient.getPhone(), patient.getWhatsappNo());
                } catch (Exception e) {
                    log.error("Failed to send cancellation notification for apptId: {}", appt.getApptId(), e);
                }
            }
        });
    }

    /**
     * Schedules refund execution to run asynchronously after transaction commits.
     * Uses TransactionSynchronization to ensure refund is only executed after DB commit.
     */
    private void scheduleRefundExecution(Long refundId) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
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


    /**
     * Validate the arguments for the cancel method
     * Code Review: COMPLETED
     */
    private void validateCancelMethodArguments(String reason, boolean isSystemInitiated, UserType actorType, String actorId) {
        // If system initiated, actorType and actorId must be null
        if (!isSystemInitiated && (actorType == null || actorId == null)) {
            throw new IllegalArgumentException("Actor type and ID must be provided for non-system initiated cancellations.");
        } else if (isSystemInitiated && (actorType != null || actorId != null)) {
            throw new IllegalArgumentException("Actor type and ID must be null for system initiated cancellations.");
        }

        // if not system initiated, reason must be provided
        if (!isSystemInitiated && StringUtils.isBlank(reason)) {
            throw new IllegalArgumentException("Cancellation reason must be provided for non-system initiated cancellations.");
        } else if (isSystemInitiated && StringUtils.isNotBlank(reason)) {
            throw new IllegalArgumentException("Cancellation reason must be null or blank for system initiated cancellations.");
        }
    }

    /**
     * Validate if the appointment status allows cancellation
     * Code Review: COMPLETED
     */
    private void validateCancellationAllowed(
            ApptStatus apptStatus,
            boolean isSystemInitiated,
            @NotNull Long facilityId,
            @NotNull UserType userType,
            @NotNull LocalDateTime apptStartsAt,
            @NotNull LocalDateTime wrtDateTime

    ) throws CancelNotAllowedInThisStatusException, CancelWindowExpiredException {
        boolean isCancellable = ApptStatus.TENTATIVE.equals(apptStatus) || ApptStatus.CONFIRMED.equals(apptStatus);
        if (!isCancellable) {
            String message = String.format("Cancellation not allowed for appointment status: %s", apptStatus);
            throw new CancelNotAllowedInThisStatusException(message, apptStatus);
        }

        // If not system initiated, check cancellation window
        if (!isSystemInitiated) {
            ApptCancellationWindow window = cancellationHelper.calculateCancellationWindow(facilityId, userType, apptStartsAt, wrtDateTime);
            if (!window.isAllowed()) {
                String message = String.format("Cancellation not allowed within the defined cancellation window for status: %s", apptStatus);
                throw new CancelWindowExpiredException(message, window);
            }
        }
    }

    /**
     * Update appt entity as cancelled and audit the change
     * Code Review: COMPLETED
     */
    private void updateApptStatusToCancelled(
            @NotNull ApptEntity appt,
            @NotNull LocalDateTime now,
            UserType actorType,
            String actorId
    ) {
        // Clone for audit
        ApptEntity oldAppt = appt.clone();

        // Update Fields
        appt.setStatus(ApptStatus.CANCELLED);
        appt.setUpdatedAt(now);
        if (actorType != null && actorId != null) {
            appt.setUpdatedByUserType(actorType);
            appt.setUpdatedBy(actorId);
        } else {
            appt.setUpdatedByUserType(null);
            appt.setUpdatedBy(null);
        }

        // Save
        apptRepo.save(appt);
        // Audit
        auditHelperService.auditUpdates(appt, oldAppt, actorType, actorId);
    }


    /**
     * Update appt payment entity as cancelled and audit the change
     * Code Review: COMPLETED
     */
    private void updateApptPaymentToCancelled(ApptPaymentEntity apptPayment, LocalDateTime now, UserType actorType, String actorId) {
        // Clone for audit
        ApptPaymentEntity oldPayment = apptPayment.clone();
        if (ApptPaymentStatus.PENDING.equals(apptPayment.getStatus())) {
            // Update Fields
            apptPayment.setStatus(ApptPaymentStatus.CANCELLED);
            apptPayment.setUpdatedAt(now);
            if (actorType != null && actorId != null) {
                apptPayment.setUpdatedByUserType(actorType);
                apptPayment.setUpdatedBy(actorId);
            } else {
                apptPayment.setUpdatedByUserType(null);
                apptPayment.setUpdatedBy(null);
            }

            // Save
            apptPaymentRepo.save(apptPayment);

            // Audit
            auditHelperService.auditUpdates(apptPayment, oldPayment, actorType, actorId);
        }
    }
}
