package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Helper class for shared appointment cancellation logic with concurrency support.
 *
 * Provides operations for status updates, slot release, and refund creation.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ApptCancellationHelper {

    private final ApptRepo apptRepo;
    private final AppSlotBookingHelper appSlotBookingHelper;
    private final ApptRefundService apptRefundService;
    private final ApptCancelledEventService apptCancelledEventService;

    //#region Core Cancellation Methods

    /**
     * Updates appointment to CANCELLED status with all related fields.
     */
    public void markAsCancelled(
            ApptEntity appt,
            String reason,
            ApptCancelReasonCode reasonCode,
            Long actorId,
            UserType actorType) {

        LocalDateTime now = LocalDateTime.now();

        appt.setStatus(ApptStatus.CANCELLED);
        appt.setCancelledAt(now);
        appt.setCancellationReason(reason);
        appt.setHoldExpiresAt(null);
        appt.setCancelledById(actorId);
        appt.setCancelledByUserType(actorType);
        appt.setCancellationReasonCode(reasonCode);
        appt.setUpdatedBy(actorId);
        appt.setUpdatedByUserType(actorType);

        apptRepo.save(appt);
    }

    /**
     * Releases a slot back to AVAILABLE status with proper audit tracking.
     */
    public void releaseSlotWithAudit(DoctorSlotEntity slot, Long userId, UserType userType) {
        if (userType == null) {
            // System cancellation - use system release method
            appSlotBookingHelper.releaseSlotBySystem(slot);
        } else {
            // User-initiated cancellation - track user in audit
            appSlotBookingHelper.releaseSlot(slot, userId, userType);
        }
    }

    //#endregion

    //#region Comprehensive Cancellation with Refund

    /**
     * Performs complete cancellation including refund creation (database only, no PG call).
     */
    public CancellationResult performCancellationWithRefund(
            ApptEntity appt,
            DoctorSlotEntity slot,
            String reason,
            ApptCancelReasonCode reasonCode,
            Long actorId,
            UserType userType,
            BigDecimal customRefundAmount) {

        // Release slot with proper audit
        releaseSlotWithAudit(slot, actorId, userType);

        // Mark appointment as cancelled
        markAsCancelled(appt, reason, reasonCode, actorId, userType);

        // Create refund entity if applicable (database only, no PG call)
        ApptRefundEntity refund = null;
        if (shouldCreateRefundForActor(appt, actorId, userType)) {
            // Build actor context for refund service
            CurrentActor actor = buildActorContext(actorId, userType, appt.getFacilityId());
            refund = apptRefundService.createRefundRequest(appt.getApptId(), actor, customRefundAmount);
        }

        boolean refundCreated = (refund != null);
        if (refundCreated) {
            log.info("Refund entity created for cancelled appointment {}: {} (PENDING)", 
                    appt.getApptId(), refund.getRefundAmount());
        }

        return new CancellationResult(refundCreated, refund);
    }

    /**
     * Performs system-initiated cancellation (no actor) with refund support.
     */
    public CancellationResult performSystemCancellation(
            ApptEntity appt,
            DoctorSlotEntity slot,
            String reason,
            ApptCancelReasonCode reasonCode) {
        
        return performCancellationWithRefund(appt, slot, reason, reasonCode, null, null, null);
    }

    //#endregion

    //#region Helper Methods

    /**
     * Checks if we should attempt to create a refund for this cancellation.
     */
    private boolean shouldCreateRefundForActor(ApptEntity appt, Long actorId, UserType userType) {
        // Free appointments don't need refunds
        if (Boolean.TRUE.equals(appt.getIsFreeAppointment())) {
            return false;
        }
        // Only create refund if we have payment
        return appt.getPaymentId() != null;
    }

    /**
     * Builds a CurrentActor context for refund processing.
     */
    private CurrentActor buildActorContext(Long actorId, UserType userType, Long facilityId) {
        // Build stub actor - only ID, type, and facility are needed for refund service
        // Other fields can be null as they're not used in refund creation
        try {
            // Try reflection to create instance without full constructor if needed
            var constructor = CurrentActor.class.getDeclaredConstructors()[0];
            constructor.setAccessible(true);
            // Fill only required params, rest null
            Object[] params = new Object[constructor.getParameterCount()];
            params[0] = actorId;        // id
            params[1] = userType;       // type  
            params[2] = facilityId;     // facilityId
            // Rest are null
            return (CurrentActor) constructor.newInstance(params);
        } catch (Exception e) {
            log.error("Failed to create actor context", e);
            throw new RuntimeException("Failed to create actor context for refund", e);
        }
    }

    //#endregion

    //#region Event Registration

    /**
     * Registers a post-commit synchronization to trigger cancellation events.
     */
    public void registerCancellationEvent(Long apptId) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptCancelledEventService.handle(apptId);
            }
        });
    }

    //#endregion

    //#region Inner Records

    /**
     * Result of cancellation operation.
     */
    public record CancellationResult(
            boolean refundCreated,
            ApptRefundEntity refund
    ) {}

    //#endregion
}
