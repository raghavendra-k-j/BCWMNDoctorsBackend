package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.i18n.Msg;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCancellationPreview;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCancellationWindow;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.RefundCalculation;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRefundRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Helper class for shared appointment cancellation logic.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Valid
public class ApptCancellationHelper {

    private final StaffAccessService staffAccessService;

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final ApptRefundRepo apptRefundRepo;
    private final MeetingParticipantRepo meetingParticipantRepo;

    private final AppSlotBookingHelper appSlotBookingHelper;
    private final ApptRefundHelper apptRefundHelper;
    private final ApptConfigHelper apptConfigHelper;
    private final AppMessageSource ms;
    private final ApptHelper apptHelper;
    private final DateTimeUtils dateTimeUtils;
    private final AuditHelperService auditHelperService;
    private final ApptNotificationSender apptNotificationSender;

    //#region Cancellation Preview

    /**
     * Provides a preview of appointment cancellation details including eligibility and refund breakdown.
     */
    public ApptCancellationPreview getApptCancellationPreview(@NotNull CurrentActor actor, @NotNull Long apptId) {
        ApptEntity apptEntity = getApptWithCancelPermissionAndStatusCheckOrThrow(actor, apptId, MApptMgmt.get_cancellation_preview_failed_title);

        ApptCancellationPreview preview = new ApptCancellationPreview();
        LocalDateTime now = LocalDateTime.now();
        Long facilityId = actor.getFacilityId();

        // Basic Properties
        preview.setApptId(apptEntity.getApptId());
        preview.setApptStartsAt(apptEntity.getStartsAt());
        preview.setApptStatus(apptEntity.getStatus());
        preview.setCanStaffEditRefundAmount(apptConfigHelper.canStaffEditRefund(facilityId));

        // Payment Status Check
        boolean isFreeAppt = Boolean.TRUE.equals(apptEntity.getIsFreeAppointment());
        preview.setFreeAppointment(isFreeAppt);

        ApptPaymentEntity apptPaymentEntity = null;
        if (!isFreeAppt) {
            apptPaymentEntity = apptHelper.getApptPaymentByIdOrThrow(apptEntity.getApptPaymentId());
            preview.setPaymentDone(ApptPaymentStatus.SUCCESS.equals(apptPaymentEntity.getStatus()));
        } else {
            preview.setPaymentDone(false);
        }

        // Calculate Window & Check Eligibility
        ApptCancellationWindow window = getCancellationWindow(
                facilityId,
                actor.getType(),
                now,
                apptEntity.getStartsAt()
        );

        // Set the composite object directly
        preview.setCancellationWindow(window);

        // Early Exit if Cancellation is blocked
        if (!window.isAllowed()) {
            return preview;
        }

        // Calculate Refund (Only needed if cancellation is allowed & paid)
        if (preview.isPaymentDone()) {
            assert apptPaymentEntity != null;
            RefundCalculation breakdown = apptRefundHelper.calculateRefundBreakdown(apptEntity, apptPaymentEntity, facilityId, now);
            preview.setRefundCalculation(breakdown);
        }

        return preview;
    }
    //#endregion


    //#region Cancellation Window Logic

    /**
     * Retrieves cancellation window configuration for the facility.
     */
    public ApptCancellationWindow getCancellationWindow(@NotNull Long facilityId, @NotNull UserType userType, @NotNull LocalDateTime now, @NotNull LocalDateTime apptStartsAt) {
        int leadTimeMinutes = apptConfigHelper.getCancellationMinLeadTimeMinutes(facilityId, userType);

        // Case 1: No lead time restriction (0 or negative)
        if (leadTimeMinutes <= 0) {
            return new ApptCancellationWindow(true, leadTimeMinutes, null, now, null);
        }

        // Case 2: Standard restriction logic
        LocalDateTime deadline = apptStartsAt.minusMinutes(leadTimeMinutes);
        boolean isDeadlinePassed = now.isAfter(deadline);
        String deadlineMessageStr = null;

        if (isDeadlinePassed) {
            String formattedDeadline = dateTimeUtils.fmtDateTime(deadline);
            String formattedMinutes = dateTimeUtils.formatMinutesHumanReadable(leadTimeMinutes);
            Msg messageKey = userType.isPatient()
                    ? MApptMgmt.cancel_appt_outside_window_detail_patient
                    : MApptMgmt.cancel_appt_outside_window_detail_staff;
            deadlineMessageStr = ms.get(messageKey, formattedMinutes, formattedDeadline);
        }

        return new ApptCancellationWindow(
                !isDeadlinePassed,
                leadTimeMinutes,
                deadline,
                now,
                deadlineMessageStr
        );
    }
    //#endregion


    //#region Validation Methods

    /**
     * Validates and retrieves appointment with permission and status checks for cancellation purpose.
     * Ensures actor has permission to cancel and appointment is in cancellable status.
     */
    public ApptEntity getApptWithCancelPermissionAndStatusCheckOrThrow(@NotNull CurrentActor actor, @NotNull Long apptId, Msg defaultErrorTitle) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), Permissions.ONLINE_APPOINTMENTS_CANCEL);
        }
        ApptEntity apptEntity = apptHelper.getApptByFacilityIdAndApptIdOrThrow(actor.getFacilityId(), apptId);

        // If Patient, make sure self cancellation is enabled and appointment belongs to him
        if (actor.getType().isPatient()) {
            // Check if appointment belongs to patient
            if (!apptEntity.getPatientId().equals(actor.getId())) {
                var error = HttpError.forbidden(
                        ms.get(defaultErrorTitle),
                        ms.get(MApptMgmt.cancel_appt_not_own_appointment_detail)
                );
                throw HttpException.fromError(error);
            }

            // Check if self cancellation is enabled
            boolean patientCancellationAllowed = apptConfigHelper.isPatientSelfCancellationEnabled(actor.getFacilityId());
            if (!patientCancellationAllowed) {
                var error = HttpError.forbidden(
                        ms.get(defaultErrorTitle),
                        ms.get(MApptMgmt.cancel_appt_self_cancellation_disabled_detail)
                );
                throw HttpException.fromError(error);
            }
        }

        // Check if appointment is in a cancellable status
        if (!isInCancelledAllowedStatus(apptEntity.getStatus())) {
            var error = HttpError.badRequest(
                    ms.get(defaultErrorTitle),
                    ms.get(MApptMgmt.cancel_appt_invalid_status_detail)
            );
            throw HttpException.fromError(error);
        }

        return apptEntity;
    }

    /**
     * Checks if the appointment is in a cancellable status.
     * Tentative and Confirmed appointments are cancellable.
     * Cancelled, Completed appointments are not cancellable.
     */
    public boolean isInCancelledAllowedStatus(ApptStatus apptStatus) {
        return ApptStatus.TENTATIVE.equals(apptStatus) || ApptStatus.CONFIRMED.equals(apptStatus);
    }
    //#endregion

    //#region Cancellation Action

    /**
     * Performs the actual cancellation
     * - Updates the appointment entity
     * - Update payment entity and creates refund if required
     * - Audit the updates
     */
    public void performApptCancellation(
            @NotNull ApptEntity apptEntity,
            ApptPaymentEntity apptPaymentEntity,
            DoctorSlotEntity doctorSlotEntity,
            RefundCalculation refundCalculation,
            BigDecimal finalRefundAmount,
            String amountEditedReason,
            @NotNull LocalDateTime now,
            Long cancelledById,
            UserType cancelledByUserType,
            String cancellationReason
    ) {
        // Release the slot
        appSlotBookingHelper.releaseSlot(doctorSlotEntity, now, cancelledByUserType, cancelledById);

        // Update Appointment Entity
        ApptEntity oldApptEntity = apptEntity.clone();
        updateApptEntityAsCancelled(apptEntity, now, cancelledById, cancelledByUserType, cancellationReason);
        apptRepo.save(apptEntity);
        auditHelperService.auditUpdates(apptEntity, oldApptEntity, cancelledById, cancelledByUserType);

        // Compute Refund Creation Required
        boolean isRefundRequired = apptPaymentEntity != null && ApptPaymentStatus.SUCCESS.equals(apptPaymentEntity.getStatus());

        // Update ApptPaymentEntity, Only if not null, and PENDING to avoid capturing payments
        if (apptPaymentEntity != null && ApptPaymentStatus.PENDING.equals(apptPaymentEntity.getStatus())) {
            ApptPaymentEntity oldPaymentEntity = apptPaymentEntity.clone();
            apptPaymentEntity.setStatus(ApptPaymentStatus.CANCELLED);
            apptPaymentEntity.setUpdatedAt(now);
            apptPaymentEntity.setUpdatedBy(cancelledById);
            apptPaymentEntity.setUpdatedByUserType(cancelledByUserType);
            apptPaymentRepo.save(apptPaymentEntity);
            auditHelperService.auditUpdates(apptPaymentEntity, oldPaymentEntity, cancelledById, cancelledByUserType);
        }

        // Update all meeting participants
        updateMeetingParticipantsIfApplicable(apptEntity, now, cancelledById, cancelledByUserType);

        // Create Refund Entity, If Applicable
        if (isRefundRequired) {
            ApptRefundEntity apptRefundEntity = createRefundEntity(
                    apptEntity, refundCalculation,
                    finalRefundAmount, amountEditedReason,
                    now, cancelledById, cancelledByUserType
            );
            apptRefundRepo.save(apptRefundEntity);
        }
    }


    /**
     * Update all the participants as cancelled
     */
    private void updateMeetingParticipantsIfApplicable(ApptEntity apptEntity, LocalDateTime now, Long cancelledById, UserType cancelledByUserType) {
        List<MeetingParticipantEntity> meetingParticipantEntities = apptHelper.getMeetingParticipantsByApptId(apptEntity.getApptId());
        List<AuditReq> participantAudits = new ArrayList<>();
        for (MeetingParticipantEntity participant : meetingParticipantEntities) {
            MeetingParticipantEntity oldParticipant = participant.clone();
            updateMeetingParticipantAsCancelled(participant, now, cancelledById, cancelledByUserType);
            meetingParticipantRepo.save(participant);
            AuditReq participantAudit = auditHelperService.prepareAuditUpdates(participant, oldParticipant, cancelledById, cancelledByUserType);
            participantAudits.add(participantAudit);
        }
        if (!participantAudits.isEmpty()) {
            auditHelperService.doAuditBatch(participantAudits);
        }
    }

    /**
     * Updates each participant for cancellation
     */
    private void updateMeetingParticipantAsCancelled(MeetingParticipantEntity participant, @NotNull LocalDateTime now, Long cancelledById, UserType cancelledByUserType) {
        participant.setSessionToken(null);
        participant.setIsLive(false);
        participant.setUpdatedAt(now);
    }

    /**
     * Update the ApptEntity fields and returns it without saving
     */
    @SuppressWarnings("ExtractMethodRecommender")
    private void updateApptEntityAsCancelled(
            ApptEntity apptEntity,
            LocalDateTime now,
            Long cancelledById, UserType cancelledByUserType,
            String cancellationReason
    ) {
        // Update Status, Time, and Actor
        apptEntity.setStatus(ApptStatus.CANCELLED);
        apptEntity.setCancelledAt(now);
        apptEntity.setCancelledById(cancelledById);
        apptEntity.setCancelledByUserType(cancelledByUserType);

        // Update Reason
        apptEntity.setCancellationReason(cancellationReason);

        // Determine and Set Reason Code
        ApptCancelReasonCode cancellationReasonCode;
        if (cancelledById == null) {
            cancellationReasonCode = ApptCancelReasonCode.PAYMENT_TIMEOUT;
        } else {
            if (cancelledByUserType.isStaff()) {
                cancellationReasonCode = ApptCancelReasonCode.STAFF_REQUEST;
            } else if (cancelledByUserType.isPatient()) {
                cancellationReasonCode = ApptCancelReasonCode.PATIENT_REQUEST;
            } else {
                throw new IllegalStateException("Invalid user type for cancellation: " + cancelledByUserType);
            }
        }
        apptEntity.setCancellationReasonCode(cancellationReasonCode);

        // Clear Hold
        apptEntity.setHoldExpiresAt(null);

        // Updated By
        apptEntity.setUpdatedAt(now);
        apptEntity.setUpdatedBy(cancelledById);
        apptEntity.setUpdatedByUserType(cancelledByUserType);
    }

    /**
     * Creates refund entity and returns it without saving
     */
    private ApptRefundEntity createRefundEntity(
            ApptEntity apptEntity,
            RefundCalculation refundCalculation,
            BigDecimal finalRefundAmount,
            String amountEditedReason,
            LocalDateTime now,
            Long createdBy, UserType createdByUserType
    ) {
        ApptRefundEntity refundEntity = new ApptRefundEntity();

        // Ids and Status
        refundEntity.setFacilityId(apptEntity.getFacilityId());
        refundEntity.setApptId(apptEntity.getApptId());
        refundEntity.setApptPaymentId(apptEntity.getApptPaymentId());
        refundEntity.setStatus(ApptRefundStatus.PENDING);

        // Tier and Amounts
        refundEntity.setRefundTier(refundCalculation.getRefundTier());
        refundEntity.setRefundPercentage(refundCalculation.getRefundPercentage());
        refundEntity.setCalculatedRefundAmount(refundCalculation.getCalculatedRefundAmount());
        refundEntity.setFinalRefundAmount(finalRefundAmount);
        refundEntity.setAmountEditedReason(amountEditedReason);

        // Timestamps and Audit
        refundEntity.setCreatedAt(now);
        refundEntity.setCreatedBy(createdBy);
        refundEntity.setCreatedByUserType(createdByUserType);
        refundEntity.setUpdatedAt(now);
        refundEntity.setUpdatedBy(createdBy);
        refundEntity.setUpdatedByUserType(createdByUserType);
        return refundEntity;
    }
    //#endregion






    //#region System Cancellation (Scheduler)

    /**
     * Result of a system-initiated cancellation.
     */
    public record SystemCancellationResult(
            boolean refundCreated,
            ApptRefundEntity refund
    ) {
    }

    /**
     * Performs system-initiated cancellation (e.g., payment timeout).
     * Used by {@link sentia.aryamba.clinic_mgmt.modules.appointments.scheduler.SlotAutoReleaseScheduler}.
     *
     * <p>Unlike user-initiated cancellation, this:
     * <ul>
     *   <li>Has no actor (cancelled by system)</li>
     *   <li>Uses PAYMENT_TIMEOUT as reason code by default</li>
     *   <li>Does not validate cancellation window (system can cancel anytime)</li>
     * </ul>
     * </p>
     *
     * @param apptEntity       The appointment to cancel
     * @param doctorSlotEntity The slot to release (may be null if slot was already released)
     * @param cancellationReason Human-readable reason for cancellation
     * @param reasonCode       The cancellation reason code (unused, determined by system)
     * @return Result indicating if refund was created
     */
    public SystemCancellationResult performSystemCancellation(
            @NotNull ApptEntity apptEntity,
            DoctorSlotEntity doctorSlotEntity,
            String cancellationReason,
            @NotNull ApptCancelReasonCode reasonCode
    ) {
        LocalDateTime now = LocalDateTime.now();

        // Fetch payment entity if applicable
        ApptPaymentEntity apptPaymentEntity = null;
        if (!Boolean.TRUE.equals(apptEntity.getIsFreeAppointment()) && apptEntity.getApptPaymentId() != null) {
            apptPaymentEntity = apptPaymentRepo.findById(apptEntity.getApptPaymentId()).orElse(null);
        }

        // Calculate refund if payment was successful
        RefundCalculation refundCalculation = null;
        BigDecimal finalRefundAmount = null;
        if (apptPaymentEntity != null && ApptPaymentStatus.SUCCESS.equals(apptPaymentEntity.getStatus())) {
            refundCalculation = apptRefundHelper.calculateRefundBreakdown(
                    apptEntity, apptPaymentEntity, apptEntity.getFacilityId(), now);
            if (refundCalculation != null) {
                finalRefundAmount = refundCalculation.getCalculatedRefundAmount();
            }
        }

        // Perform cancellation (null for cancelledById indicates system)
        performApptCancellation(
                apptEntity,
                apptPaymentEntity,
                doctorSlotEntity,
                refundCalculation,
                finalRefundAmount,
                null, // No amount edited reason for system cancellation
                now,
                null, // System - no user ID
                null, // System - no user type
                cancellationReason
        );

        // Return result
        if (finalRefundAmount != null) {
            ApptRefundEntity refund = apptRefundRepo.findByApptId(apptEntity.getApptId()).orElse(null);
            return new SystemCancellationResult(true, refund);
        }
        return new SystemCancellationResult(false, null);
    }

    //#endregion


    //#region Post-Commit Event Registration

    /**
     * Registers a post-commit callback to send cancellation notification asynchronously.
     * Should be called within the transaction that performs the cancellation.
     *
     * <p>The notification is sent only after the transaction commits successfully,
     * ensuring data consistency.</p>
     *
     * @param apptId The appointment ID for which to send the cancellation notification
     */
    public void registerCancellationEvent(@NotNull Long apptId) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                log.info("Sending cancellation notification for appointment ID: {}", apptId);
                apptNotificationSender.sendCancelledNotification(apptId);
            }
        });
    }

    //#endregion
}
