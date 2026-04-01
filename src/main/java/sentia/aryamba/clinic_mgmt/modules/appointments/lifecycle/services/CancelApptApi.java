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
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.config.ApptThreadConfiguration;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.CancelNotAllowedInThisStatusException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.CancelWindowExpiredException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.ApptCancellationWindow;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.RefundCalculation;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptRefundPolicy;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptRefundPolicyType;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.ApptMeetingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.services.ApptNotificationDtoMapper;
import sentia.aryamba.clinic_mgmt.modules.appointments.refund.services.ApptRefundExecutorService;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptCancellationRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptCancellationReasonMasterRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRefundRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.AppSlotBookingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptDtoBuilder;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.notification.config.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationRecipient;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationSender;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationMessageHandler;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentPatient;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
    private final ApptCancellationReasonMasterRepo apptCancellationReasonMasterRepo;
    private final ApptRefundRepo apptRefundRepo;
    private final ApptRefundExecutorService apptRefundExecutorService;
    private final StaffHelperService staffHelperService;
    private final ApptDtoBuilder apptDtoBuilder;

    @Qualifier(ApptThreadConfiguration.APPT_REFUND_EXECUTOR)
    private final ExecutorService apptRefundExecutor;

    @Qualifier(ApptThreadConfiguration.APPT_NOTIFICATION_EXECUTOR)
    private final ExecutorService notificationExecutor;

    private final NotificationMessageHandler notificationMessageHandler;
    private final ApptMessageDataMapper apptMessageDataMapper;
    private final PatientHelperService patientHelperService;
    private final NotificationSender notificationSender;
    private final ApptNotificationDtoMapper notificationDtoMapper;
    private final AppMessageSource ms;

    //#region Main Entry Point

    /**
     * Cancel the appointment
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.READ_COMMITTED)
    public ApptDetails cancel(
            @NotNull Long apptId,
            String reasonCode,
            String reason,
            BigDecimal customRefundAmount,
            boolean isSystemInitiated,
            UserType actorType, String actorId,
            String errorTitle
    ) throws CancelNotAllowedInThisStatusException, CancelWindowExpiredException {
        // Validate method arguments
        validateCancelMethodArguments(reasonCode, reason, customRefundAmount, isSystemInitiated, actorType, actorId);

        // Check permissions and lock appointment
        LocalDateTime now = LocalDateTime.now();

        // Lock appointment lifecycle for cancellation
        apptHelper.lockApptLifecycle(apptId);


        // Fetch appointment and payment entities
        ApptEntity appt = apptHelper.fetchAndAssertApptById(apptId, errorTitle);
        ApptStatus apptStatus = appt.getStatus();

        // Clear expiry flags if appointment was expired (being explicitly cancelled now)
        if (Boolean.TRUE.equals(appt.getIsExpired())) {
            apptHelper.clearExpiryFlags(appt);
        }

        // Validate if cancellation is allowed
        validateCancellationAllowed(
                apptStatus, isSystemInitiated, appt.getFacilityId(), actorType, appt.getStartsAt(), now);

        if (!isSystemInitiated) {
            cancellationHelper.assertNoCancellationRestriction(
                    appt, actorType, ms.get(MApptMgmt.cancel_appt_failed_title));
        }

        // Check if meeting is live before allowing cancellation
        if (!isSystemInitiated && shouldBlockForGenericLiveMeeting(appt, actorType)) {
            HttpError error = HttpError.conflict(ms.get(MApptMgmt.cancel_appt_meeting_live_detail));
            throw HttpException.fromError(ms.get(MApptMgmt.cancel_appt_failed_title), error);
        }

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

        validateCustomRefundAmount(customRefundAmount, isSystemInitiated, actorType, isFreeAppt, apptPayment, errorTitle);
        ApptCancellationReasonMasterEntity reasonMaster = resolveCancellationReason(appt.getFacilityId(), reasonCode, isSystemInitiated, actorType);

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
        createCancellationEntity(appt, isFreeAppt, apptPayment, reasonMaster, reasonCode, reason, customRefundAmount, isSystemInitiated, actorType, actorId, now);


        // If online consultation, ensure meeting participants are cleared
        if (ConsultationMode.ONLINE.equals(appt.getConsultationMode()) && appt.getMeetingId() != null) {
            // Always clear participant sessions on cancel
            apptMeetingHelper.clearAllParticipantSessions(appt.getMeetingId(), now, actorType, actorId);
            // Only set meeting ended if it was actually started
            if (apptMeetingHelper.isMeetingStarted(appt.getMeetingId())) {
                apptMeetingHelper.setMeetingEnded(appt.getMeetingId(), now, actorType, actorId);
            }
        }


        return apptDtoBuilder.buildApptDetails(appt, buildCurrentActor(appt.getFacilityId(), actorType, actorId));
    }

    //#endregion

    //#region Entity Updates

    /**
     * Create appointment cancellation entity
     */
    private void createCancellationEntity(
            ApptEntity appt, boolean isFreeAppt,
            ApptPaymentEntity apptPayment,
            ApptCancellationReasonMasterEntity reasonMaster,
            String reasonCode,
            String reason,
            BigDecimal customRefundAmount,
            boolean isSystemInitiated,
            UserType actorType, String actorId, LocalDateTime now
    ) {
        boolean isPaymentReceived = !isFreeAppt && Boolean.TRUE.equals(apptPayment.getIsPaymentReceived());
        RefundCalculation refundCalc = null;
        BigDecimal totalAmount = null;
        BigDecimal netAmount = null;
        if (!isFreeAppt) {
            totalAmount = apptPayment.getTotalAmount();
            if (isPaymentReceived) {
                netAmount = apptPayment.getNetAmount();
                refundCalc = cancellationHelper.calculateRefund(
                        appt.getFacilityId(), appt.getStartsAt(), now, totalAmount, netAmount, false
                );
            }
        }
        RefundOutcome refundOutcome = determineRefundOutcome(
                reasonMaster,
                customRefundAmount,
                isPaymentReceived,
                totalAmount,
                netAmount,
                refundCalc,
                actorType
        );

        ApptCancellationEntity entity = new ApptCancellationEntity();
        entity.setApptId(appt.getApptId());
        entity.setApptCancellationReasonCode(reasonCode);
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

        // Determine if PG fee was absorbed by clinic (only set for FIXED_PERCENTAGE policy).
        // null = TIME_BASED or CUSTOM (not applicable); true = clinic absorbed; false = user absorbed.
        Boolean pgFeeAbsorbed = null;
        if (isPaymentReceived && reasonMaster != null && reasonMaster.getRefundPolicy() != null) {
            ApptRefundPolicy policy = reasonMaster.getRefundPolicy();
            if (ApptRefundPolicyType.FIXED_PERCENTAGE.equals(policy.getType())) {
                pgFeeAbsorbed = Boolean.TRUE.equals(policy.getAbsorbPgFee());
            }
        }
        entity.setPgFeeAbsorbed(pgFeeAbsorbed);

        Long refundIdForAsyncExecution = null;

        if (isPaymentReceived) {
            entity.setRefundTier(refundOutcome.refundTier());
            entity.setRefundPercentage(refundOutcome.refundPercentage());
            entity.setCalculatedRefundAmount(refundCalc.getCalculatedRefundAmount());
            BigDecimal finalRefundAmount = refundOutcome.finalRefundAmount();
            boolean isRefundIneligible = refundOutcome.isRefundIneligible();

            BigDecimal persistedRefundAmount = isRefundIneligible ? BigDecimal.ZERO : finalRefundAmount;
            entity.setRefundAmount(persistedRefundAmount);

            // Update refundedAmount on ApptPaymentEntity for quick list queries
            apptPayment.setRefundedAmount(persistedRefundAmount);
            apptPayment.setUpdatedAt(now);
            apptPaymentRepo.save(apptPayment);

            if (isRefundIneligible) {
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
                        .refundTier(refundOutcome.refundTier())
                        .refundPercentage(refundOutcome.refundPercentage())
                        .calculatedRefundAmount(refundCalc.getCalculatedRefundAmount())
                        .finalRefundAmount(persistedRefundAmount)
                        .amountEditedReason(refundOutcome.amountEditedReason())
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

        // Post-commit: Send cancellation notification to patient asynchronously
        final boolean finalIsPaymentReceived = isPaymentReceived;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                notificationExecutor.submit(() -> {
                    try {
                        PatientEntity patient = patientHelperService.getByFacilityIdAndPatientId(appt.getFacilityId(), appt.getPatientId());
                        StaffEntity staff = staffHelperService.fetchAndAssertDoctor(appt.getFacilityId(), appt.getDoctorId(), "Failed to fetch doctor for notification after cancellation");
                        DoctorEntity doctorEntity = staffHelperService.requireDoctorEntityDoctor(staff);
                        sendNotification(appt, patient, staff, doctorEntity, isSystemInitiated, actorType, reason, finalIsPaymentReceived);
                    } catch (Exception e) {
                        log.error("Failed to send cancellation notification for apptId: {}", appt.getApptId(), e);
                    }
                });
            }
        });
    }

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

    //#endregion

    //#region Refund Scheduling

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

    //#endregion

    //#region Validation Helpers

    /**
     * Validate the arguments for the cancel method
     * Code Review: COMPLETED
     */
    private void validateCancelMethodArguments(String reasonCode, String reason, BigDecimal customRefundAmount, boolean isSystemInitiated, UserType actorType, String actorId) {
        // If system initiated, actorType and actorId must be null
        if (!isSystemInitiated && (actorType == null || actorId == null)) {
            throw new IllegalArgumentException("Actor type and ID must be provided for non-system initiated cancellations.");
        } else if (isSystemInitiated && (actorType != null || actorId != null)) {
            throw new IllegalArgumentException("Actor type and ID must be null for system initiated cancellations.");
        }

        if (isSystemInitiated && StringUtils.isBlank(reasonCode)) {
            throw new IllegalArgumentException("Cancellation reason code must be provided for system initiated cancellations.");
        }

        // if not system initiated, reason must be provided
        if (!isSystemInitiated && StringUtils.isBlank(reason)) {
            throw new IllegalArgumentException("Cancellation reason must be provided for non-system initiated cancellations.");
        } else if (isSystemInitiated && StringUtils.isNotBlank(reason)) {
            throw new IllegalArgumentException("Cancellation reason must be null or blank for system initiated cancellations.");
        }

        if (customRefundAmount != null && isSystemInitiated) {
            throw new IllegalArgumentException("Custom refund amount must be null for system initiated cancellations.");
        }
        if (customRefundAmount != null && !UserType.STAFF.equals(actorType)) {
            throw new IllegalArgumentException("Custom refund amount is only supported for staff initiated cancellations.");
        }
    }

    private ApptCancellationReasonMasterEntity resolveCancellationReason(Long facilityId, String reasonCode, boolean isSystemInitiated, UserType actorType) {
        if (StringUtils.isBlank(reasonCode)) {
            return null;
        }

        ApptCancellationReasonMasterEntity reason = apptCancellationReasonMasterRepo
                .findByFacilityIdAndApptCancellationReasonCodeAndIsActiveTrue(facilityId, reasonCode)
                .orElseThrow(() -> new IllegalArgumentException("Invalid cancellation reason code for facility: " + reasonCode));

        if (!Boolean.TRUE.equals(reason.getIsActive())) {
            throw new IllegalArgumentException("Cancellation reason is inactive: " + reasonCode);
        }

        if (isSystemInitiated) {
            return reason;
        }

        if (UserType.STAFF.equals(actorType) && !Boolean.TRUE.equals(reason.getShowToStaff())) {
            throw new IllegalArgumentException("Cancellation reason is not allowed for staff: " + reasonCode);
        }
        if (UserType.PATIENT.equals(actorType) && !Boolean.TRUE.equals(reason.getShowToPatient())) {
            throw new IllegalArgumentException("Cancellation reason is not allowed for patient: " + reasonCode);
        }
        return reason;
    }

    private RefundOutcome determineRefundOutcome(
            ApptCancellationReasonMasterEntity reasonMaster,
            BigDecimal customRefundAmount,
            boolean isPaymentReceived,
            BigDecimal totalAmount,
            BigDecimal netAmount,
            RefundCalculation refundCalc,
            UserType actorType
    ) {
        if (!isPaymentReceived) {
            return new RefundOutcome(null, null, BigDecimal.ZERO, true, null);
        }
        if (refundCalc == null) {
            throw new IllegalStateException("Refund calculation is required when payment is received.");
        }
        if (reasonMaster == null || reasonMaster.getRefundPolicy() == null || reasonMaster.getRefundPolicy().getType() == null) {
            return buildManualOrLegacyOutcome(customRefundAmount, refundCalc);
        }

        ApptRefundPolicy policy = reasonMaster.getRefundPolicy();

        if (ApptRefundPolicyType.TIME_BASED.equals(policy.getType())) {
            if (customRefundAmount != null) {
                throw new IllegalArgumentException("Custom refund amount is not allowed for TIME_BASED reasons.");
            }
            return new RefundOutcome(
                    refundCalc.getRefundTier(),
                    refundCalc.getRefundPercentage(),
                    refundCalc.getRefundAmount(),
                    Boolean.TRUE.equals(refundCalc.getIsBelowMinRefundThreshold()),
                    null
            );
        }

        if (ApptRefundPolicyType.FIXED_PERCENTAGE.equals(policy.getType())) {
            if (customRefundAmount != null) {
                throw new IllegalArgumentException("Custom refund amount is not allowed for FIXED_PERCENTAGE reasons.");
            }

            Integer refundPercentage = policy.getRefundPercentage();
            Boolean absorbPgFee = policy.getAbsorbPgFee();
            if (refundPercentage == null || refundPercentage < 0 || refundPercentage > 100) {
                throw new IllegalArgumentException("refundPercentage must be in range [0,100].");
            }
            if (absorbPgFee == null) {
                throw new IllegalArgumentException("absorbPgFee is required for FIXED_PERCENTAGE reasons.");
            }

            BigDecimal baseAmount = absorbPgFee ? totalAmount : netAmount;
            BigDecimal finalRefundAmount = baseAmount
                    .multiply(BigDecimal.valueOf(refundPercentage))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            boolean isRefundIneligible = finalRefundAmount.compareTo(BigDecimal.ZERO) <= 0
                    || finalRefundAmount.compareTo(refundCalc.getMinRefundProcessingThreshold()) < 0;

            return new RefundOutcome(
                    refundCalc.getRefundTier(),
                    refundPercentage,
                    finalRefundAmount,
                    isRefundIneligible,
                    "fixed refund policy applied during cancellation"
            );
        }

        if (ApptRefundPolicyType.CUSTOM_FIXED_AMOUNT.equals(policy.getType())) {
            if (!UserType.STAFF.equals(actorType)) {
                throw new IllegalArgumentException("CUSTOM_FIXED_AMOUNT reasons are only supported for staff.");
            }
            if (customRefundAmount == null) {
                throw new IllegalArgumentException("customRefundAmount is required for CUSTOM_FIXED_AMOUNT reasons.");
            }
            return buildManualOrLegacyOutcome(customRefundAmount, refundCalc);
        }

        return buildManualOrLegacyOutcome(customRefundAmount, refundCalc);
    }

    private RefundOutcome buildManualOrLegacyOutcome(BigDecimal customRefundAmount, RefundCalculation refundCalc) {
        if (customRefundAmount == null) {
            return new RefundOutcome(
                    refundCalc.getRefundTier(),
                    refundCalc.getRefundPercentage(),
                    refundCalc.getRefundAmount(),
                    Boolean.TRUE.equals(refundCalc.getIsBelowMinRefundThreshold()),
                    null
            );
        }

        BigDecimal minRefundThreshold = refundCalc.getMinRefundProcessingThreshold();
        boolean isRefundIneligible = customRefundAmount.compareTo(BigDecimal.ZERO) <= 0
                || customRefundAmount.compareTo(minRefundThreshold) < 0;
        return new RefundOutcome(
                refundCalc.getRefundTier(),
                refundCalc.getRefundPercentage(),
                customRefundAmount,
                isRefundIneligible,
                "customRefundAmount override during cancellation"
        );
    }

    private record RefundOutcome(
            RefundTier refundTier,
            Integer refundPercentage,
            BigDecimal finalRefundAmount,
            boolean isRefundIneligible,
            String amountEditedReason
    ) {
    }

    private void validateCustomRefundAmount(
            BigDecimal customRefundAmount,
            boolean isSystemInitiated,
            UserType actorType,
            boolean isFreeAppt,
            ApptPaymentEntity apptPayment,
            String errorTitle
    ) {
        if (customRefundAmount == null) {
            return;
        }

        if (isSystemInitiated || !UserType.STAFF.equals(actorType)) {
            throw new IllegalArgumentException("Custom refund amount can only be provided for staff initiated cancellations.");
        }
        if (isFreeAppt) {
            throw new IllegalArgumentException("Custom refund amount is not allowed for free appointments.");
        }
        if (apptPayment == null || !Boolean.TRUE.equals(apptPayment.getIsPaymentReceived())) {
            throw new IllegalArgumentException("Custom refund amount is allowed only when payment has been received.");
        }
        if (customRefundAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Custom refund amount cannot be negative.");
        }

        BigDecimal maxRefundAmount = apptPayment.getTotalAmount() != null ? apptPayment.getTotalAmount() : BigDecimal.ZERO;
        if (customRefundAmount.compareTo(maxRefundAmount) > 0) {
            throw new IllegalArgumentException(String.format("Custom refund amount cannot exceed total amount of %s.", maxRefundAmount));
        }
    }

    private CurrentActor buildCurrentActor(Long facilityId, UserType actorType, String actorId) {
        if (actorType == null || actorId == null) {
            return null;
        }

        if (UserType.STAFF.equals(actorType)) {
            CurrentStaff actor = new CurrentStaff();
            actor.setType(actorType);
            actor.setFacilityId(facilityId);
            actor.setId(Long.valueOf(actorId));
            return actor;
        }

        if (UserType.PATIENT.equals(actorType)) {
            CurrentPatient actor = new CurrentPatient();
            actor.setType(actorType);
            actor.setFacilityId(facilityId);
            actor.setPatientId(actorId);
            return actor;
        }

        throw new IllegalArgumentException("Unsupported actor type: " + actorType);
    }

    private boolean shouldBlockForGenericLiveMeeting(ApptEntity appt, UserType actorType) {
        if (!apptMeetingHelper.shouldBlockModifyForLiveMeeting(appt, actorType)) {
            return false;
        }
        return !(UserType.STAFF.equals(actorType) && apptMeetingHelper.haveDoctorAndPatientJoined(appt));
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

    //#endregion

    //#region Post-Commit Event Handling

    /**
     * Send cancellation notification to patient.
     * Handles Email, SMS, and WhatsApp notifications based on enabled channels.
     */
    private void sendNotification(
            ApptEntity appt,
            PatientEntity patient,
            StaffEntity staff,
            DoctorEntity doctor,
            boolean isSystemInitiated,
            UserType cancelledByUserType,
            String cancellationReason,
            boolean isPaymentReceived
    ) {
        sendEmailNotification(appt, patient, staff, doctor, isSystemInitiated, cancelledByUserType, cancellationReason, isPaymentReceived);
        sendWhatsappAndSmsNotification(appt, patient, staff);
    }

    /**
     * Send email notification for appointment cancellation.
     */
    private void sendEmailNotification(
            ApptEntity appt,
            PatientEntity patient,
            StaffEntity staff,
            DoctorEntity doctor,
            boolean isSystemInitiated,
            UserType cancelledByUserType,
            String cancellationReason,
            boolean isPaymentReceived
    ) {
        var cancellationDto = notificationDtoMapper.buildCancelledPatientDto(
                appt, patient, staff, doctor,
                isSystemInitiated, cancelledByUserType, cancellationReason, isPaymentReceived);
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail(patient.getEmail());
        notificationSender.sendNotification(MessageTemplateKeys.APPT_CANCELLED_PATIENT, recipient, cancellationDto);
    }

    /**
     * Send WhatsApp and SMS notifications for appointment cancellation.
     */
    private void sendWhatsappAndSmsNotification(ApptEntity appt, PatientEntity patient, StaffEntity staff) {
        if (StringUtils.isNotBlank(patient.getPhone()) || StringUtils.isNotBlank(patient.getWhatsappNo())) {
            ApptMessageData apptMessageData = apptMessageDataMapper.cancelAppointment(appt, patient, staff);
            notificationMessageHandler.triggerNotification(
                    apptMessageData, NotificationUseCase.AppointmentCancelledPatient,
                    patient.getPhone(), patient.getWhatsappNo());
        }
    }

    //#endregion
}
