package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services;


import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.RefundCalculation;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptCancellationRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class CancellationPersistenceService {

    private final AuditHelperService auditHelperService;
    private final ApptRepo apptRepo;
    private final ApptCancellationRepo apptCancellationRepo;


    public void persistFreeApptCancellation(
            @NotNull ApptEntity appt,
            @NotNull ApptPaymentEntity apptPayment,
            String cancellationReason,
            @NotNull LocalDateTime now,
            boolean isSystemInitiated,
            UserType actorType,
            String actorId
    ) {
        // Update Appointment Status to cancelled
        updateApptStatusToCancelled(appt, now, actorType, actorId);

        // Persist Cancellation Entity
        persistCancellationEntity(
                appt.getApptId(),
                cancellationReason,
                isSystemInitiated,
                null,
                now, actorType, actorId
        );
    }

    /**
     * Update the ApptEntity status to CANCELLED
     * Code Review: COMPLETE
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


    private void persistCancellationEntity(
            @NotNull Long apptId,
            @NotNull String cancellationReason,
            @NotNull Boolean isSystemInitiated,
            RefundCalculation refundCalculation,
            @NotNull LocalDateTime now,
            UserType cancelledByUserType,
            String cancelledBy
    ) {
        ApptCancellationEntity entity = new ApptCancellationEntity();
        entity.setApptId(apptId);
        entity.setCancellationReason(cancellationReason);
        entity.setCancelledAt(now);
        entity.setIsSystemInitiated(isSystemInitiated);
        entity.setCancelledByUserType(cancelledByUserType);
        entity.setCancelledBy(cancelledBy);

        if (refundCalculation != null) {
            entity.setRefundTier(refundCalculation.getRefundTier());
            entity.setRefundPercentage(refundCalculation.getRefundPercentage());
            entity.setCalculatedRefundAmount(refundCalculation.getCalculatedRefundAmount());
            entity.setRefundAmount(refundCalculation.getRefundAmount());
            if (refundCalculation.getIsBelowMinRefundThreshold()) {
                entity.setIneligibleReason(RefundIneligibleReason.BELOW_MIN_AMOUNT);
                entity.setRefundStatus(CancellationRefundStatus.INELIGIBLE);
            } else {
                entity.setIneligibleReason(null);
                entity.setRefundStatus(CancellationRefundStatus.CREATED);
            }
        } else {
            entity.setRefundTier(null);
            entity.setRefundPercentage(null);
            entity.setRefundAmount(null);
            entity.setIneligibleReason(null);
        }


        // Set audit fields
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        if (cancelledByUserType != null && cancelledBy != null) {
            entity.setCreatedByUserType(cancelledByUserType);
            entity.setCreatedBy(cancelledBy);
            entity.setUpdatedByUserType(cancelledByUserType);
            entity.setUpdatedBy(cancelledBy);
        } else {
            entity.setCreatedByUserType(null);
            entity.setCreatedBy(null);
            entity.setUpdatedByUserType(null);
            entity.setUpdatedBy(null);
        }
        apptCancellationRepo.save(entity);
    }

}
