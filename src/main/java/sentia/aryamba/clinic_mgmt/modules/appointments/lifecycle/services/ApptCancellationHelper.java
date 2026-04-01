package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.AppApptConfig;
import sentia.aryamba.clinic_mgmt.config.AppPaymentConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundTier;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.ApptCancellationRestriction;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.ApptCancellationWindow;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.RefundCalculation;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.ApptMeetingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Helper class for appointment cancellation related calculations and DTO building.
 * <li>Calculates {@link ApptCancellationWindow}</li>
 * <li>Calculates {@link RefundCalculation}</li>
 * Code Review: COMPLETED
 */
@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class ApptCancellationHelper {

    private final AppPaymentConfig appPaymentConfig;
    private final AppApptConfig appApptConfig;
    private final ApptConfigHelper apptConfigHelper;
    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;
    private final ApptMeetingHelper apptMeetingHelper;

    /**
     * Calculates the appointment cancellation window details.
     * Code Review: COMPLETE
     */
    public ApptCancellationWindow calculateCancellationWindow(
            @NotNull Long facilityId,
            @NotNull UserType userType,
            @NotNull LocalDateTime apptStartsAt,
            @NotNull LocalDateTime wrtDateTime
    ) {
        int leadTimeMinutes = apptConfigHelper.getCancellationMinLeadTimeMinutes(facilityId, userType);

        // Negative value means cancellation is allowed at any time (even after appointment starts)
        if (leadTimeMinutes < 0) {
            return new ApptCancellationWindow(true, leadTimeMinutes, null, wrtDateTime);
        }

        // Calculate cancellation deadline
        // For leadTimeMinutes == 0: deadline is appointment start time (can cancel up to start)
        // For leadTimeMinutes > 0: deadline is leadTimeMinutes before appointment start
        // Example:
        // apptStartsAt = 01 Jan 2026 10:00 AM
        // leadTimeMinutes = 60
        // cancellationDeadline = 01 Jan 2026 09:00 AM (60 minutes before)
        LocalDateTime cancellationDeadline = apptStartsAt.minusMinutes(leadTimeMinutes);

        // Determine if cancellation is allowed at wrtDateTime

        // Example:
        // wrtDateTime = 01 Jan 2026 08:30 AM
        // cancellationDeadline = 01 Jan 2026 09:00 AM
        // isCancellationAllowed = true (08:30 AM is before 09:00 AM)
        boolean isCancellationAllowed = !wrtDateTime.isAfter(cancellationDeadline);
        return new ApptCancellationWindow(isCancellationAllowed, leadTimeMinutes, cancellationDeadline, wrtDateTime);
    }


    /**
     * Calculates applicable refund based on facility policy and cancellation timing.
     * Code Review: COMPLETED
     */
    public RefundCalculation calculateRefund(
            @NotNull Long facilityId,
            @NotNull LocalDateTime apptStartsAt,
            @NotNull LocalDateTime wrtDateTime,
            @NotNull BigDecimal totalAmount,
            @NotNull BigDecimal netAmount,
            boolean isPostCancellationRefund
    ) {
        int earlyRefundCutoffMinutes = apptConfigHelper.getEarlyRefundCutoffMinutes(facilityId);
        int earlyRefundPercentage = apptConfigHelper.getEarlyRefundPercentage(facilityId);
        int lateRefundPercentage = apptConfigHelper.getLateRefundPercentage(facilityId);

        if (earlyRefundPercentage > 100 || lateRefundPercentage > 100) {
            throw new IllegalArgumentException("Refund percentages must be 0-100");
        }

        LocalDateTime earlyRefundCutoffTime = apptStartsAt.minusMinutes(earlyRefundCutoffMinutes);

        RefundTier refundTier;
        int refundPercentage;
        BigDecimal refundCalculationBase;

        // Logic:
        // Post-cancellation = Full Refund of Total Amount (Clinic absorbs fee)
        // Standard = % of Net Amount (User absorbs fee)
        if (isPostCancellationRefund) {
            refundTier = RefundTier.FULL_REFUND;
            refundPercentage = 100;
            refundCalculationBase = totalAmount;
        } else {
            boolean isEarly = !wrtDateTime.isAfter(earlyRefundCutoffTime);
            refundTier = isEarly ? RefundTier.EARLY : RefundTier.LATE;
            refundPercentage = isEarly ? earlyRefundPercentage : lateRefundPercentage;
            refundCalculationBase = netAmount;
        }

        BigDecimal calculatedRefundAmount = refundCalculationBase
                .multiply(BigDecimal.valueOf(refundPercentage))
                .divide(BigDecimal.valueOf(100), appPaymentConfig.getDecimalPlaces(), appPaymentConfig.getRoundingMode());

        BigDecimal minThreshold = appApptConfig.getApptMinRefundAmt();
        boolean isBelowThreshold = calculatedRefundAmount.compareTo(minThreshold) < 0;

        return RefundCalculation.builder()
                .refundTier(refundTier)
                .earlyRefundCutoffMinutes(earlyRefundCutoffMinutes)
                .earlyRefundCutoffTime(earlyRefundCutoffTime)
                .refundPercentage(refundPercentage)
                .calculatedRefundAmount(calculatedRefundAmount)
                .minRefundProcessingThreshold(minThreshold)
                .isBelowMinRefundThreshold(isBelowThreshold)
                .refundAmount(isBelowThreshold ? BigDecimal.ZERO : calculatedRefundAmount)
                .policyInfo(RefundCalculation.PolicyInfo.builder()
                        .earlyPercentage(earlyRefundPercentage)
                        .latePercentage(lateRefundPercentage)
                        .earlyRefundCutoffMinutes(earlyRefundCutoffMinutes)
                        .build())
                .build();
    }

    public void assertApptInCancellableStatus(@NotNull ApptStatus status, @NotNull String errorTitle) {
        boolean isCancellable = ApptStatus.TENTATIVE.equals(status) || ApptStatus.CONFIRMED.equals(status);
        if (!isCancellable) {
            String error = ms.get(MApptMgmt.appt_cancel_common_not_in_cancellable_status_detail);
            throw HttpException.fromError(errorTitle, HttpError.conflict(error));
        }
    }

    public ApptCancellationRestriction getCancellationRestriction(@NotNull ApptEntity appt, @NotNull UserType userType) {
        if (!apptMeetingHelper.shouldBlockPatientCancellationAfterBothJoined(appt, userType)) {
            return null;
        }

        return new ApptCancellationRestriction(
                ApptCancellationRestriction.PATIENT_ONLY_BLOCK_AFTER_BOTH_JOINED,
                ms.get(MApptMgmt.appt_cancel_common_cancellation_unavailable_after_patient_joined_for_patient_detail)
        );
    }

    public void assertNoCancellationRestriction(@NotNull ApptEntity appt, @NotNull UserType userType, @NotNull String errorTitle) {
        ApptCancellationRestriction restriction = getCancellationRestriction(appt, userType);
        if (restriction == null) {
            return;
        }

        throw HttpException.fromError(errorTitle, HttpError.conflict(restriction.getMessage()));
    }
}
