package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.AppApptConfig;
import sentia.aryamba.clinic_mgmt.config.AppPaymentConfig;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundTier;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.ApptCancellationWindowDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.RefundCalculation;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Code Review: COMPLETED
 */
@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class CancellationHelper {

    private final AppPaymentConfig appPaymentConfig;
    private final AppApptConfig appApptConfig;
    private final ApptConfigHelper apptConfigHelper;

    /**
     * Builds an {@link ApptCancellationWindowDto} that contains information about the cancellation window
     * Code Review: COMPLETE
     */
    public ApptCancellationWindowDto buildCancellationWindowDto(
            @NotNull Long facilityId,
            @NotNull UserType userType,
            @NotNull LocalDateTime apptStartsAt,
            @NotNull LocalDateTime wrtDateTime
    ) {
        int leadTimeMinutes = apptConfigHelper.getCancellationMinLeadTimeMinutes(facilityId, userType);
        // If lead time is zero, cancellation is allowed anytime
        if (leadTimeMinutes == 0) {
            return new ApptCancellationWindowDto(apptStartsAt, leadTimeMinutes, null, wrtDateTime, true);
        }

        // Calculate cancellation deadline
        // Example:
        // apptStartsAt = 01 Jan 2026 10:00 AM
        // leadTimeMinutes = 60
        // cancellationDeadline must be 60 minutes before apptStartsAt = 01 Jan 2026 09:00 AM
        LocalDateTime cancellationDeadline = apptStartsAt.minusMinutes(leadTimeMinutes);

        // Determine if cancellation is allowed at wrtDateTime

        // Example:
        // wrtDateTime = 01 Jan 2026 08:30 AM
        // cancellationDeadline = 01 Jan 2026 09:00 AM
        // isCancellationAllowed = true (08:30 AM is before 09:00 AM)
        boolean isCancellationAllowed = !wrtDateTime.isAfter(cancellationDeadline);

        return new ApptCancellationWindowDto(
                apptStartsAt,
                leadTimeMinutes,
                cancellationDeadline,
                wrtDateTime,
                isCancellationAllowed
        );
    }


    /**
     * Calculates the applicable refund based on the cancellation time and refund policy.
     * Code Review: COMPLETE
     */
    public RefundCalculation calculateRefund(
            @NotNull Long facilityId,
            @NotNull LocalDateTime apptStartsAt,
            @NotNull LocalDateTime wrtDateTime,
            @NotNull BigDecimal amountPaid,
            @NotNull BigDecimal pgFee,
            boolean isPostCancellationRefund
    ) {
        int earlyRefundCutoffMinutes = apptConfigHelper.getEarlyRefundCutoffMinutes(facilityId);
        int earlyRefundPercentage = apptConfigHelper.getEarlyRefundPercentage(facilityId);
        int lateRefundPercentage = apptConfigHelper.getLateRefundPercentage(facilityId);

        // Validate refund percentages are within valid range
        if (earlyRefundPercentage > 100 || lateRefundPercentage > 100) {
            throw new IllegalArgumentException("Refund percentages must be between 0 and 100");
        }

        // Calculate net amount after PG fee deduction
        BigDecimal amountAfterPgFee = amountPaid.subtract(pgFee);

        // Validate that amount after PG fee is non-negative
        if (amountAfterPgFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("PG Fee cannot exceed Total Amount Paid");
        }

        // Calculate early refund cutoff time
        // Example:
        // apptStartsAt = 01 Jan 2026 10:00 AM
        // earlyRefundCutoffMinutes = 1440 (24 hours)
        // earlyRefundCutoffTime = 31 Dec 2025 10:00 AM
        LocalDateTime earlyRefundCutoffTime = apptStartsAt.minusMinutes(earlyRefundCutoffMinutes);

        // Determine refund tier based on timing and post-cancellation status
        // FULL_REFUND if payment was received after cancellation
        // EARLY if cancellation is before cutoff time
        // LATE if cancellation is at or after cutoff time
        RefundTier refundTier;
        int refundPercentage;

        if (isPostCancellationRefund) {
            // Payment was received after cancellation - full refund applies
            refundTier = RefundTier.FULL_REFUND;
            refundPercentage = 100;
        } else {
            // Determine tier based on timing relative to cutoff
            refundTier = wrtDateTime.isBefore(earlyRefundCutoffTime) ? RefundTier.EARLY : RefundTier.LATE;
            // Assign corresponding refund percentage
            refundPercentage = refundTier == RefundTier.EARLY ? earlyRefundPercentage : lateRefundPercentage;
        }

        // Calculate refund amount: (amountAfterPgFee × percentage) / 100
        BigDecimal calculatedRefundAmount = amountAfterPgFee
                .multiply(BigDecimal.valueOf(refundPercentage))
                .divide(BigDecimal.valueOf(100), appPaymentConfig.getDecimalPlaces(), appPaymentConfig.getRoundingMode());

        // Determine if calculated refund amount is below minimum processing threshold
        // Example:
        // minRefundProcessingThreshold = INR 1.00
        // calculatedRefundAmount = INR 0.5
        BigDecimal minRefundProcessingThreshold = appApptConfig.getApptMinRefundAmt();
        boolean isBelowMinRefundThreshold = calculatedRefundAmount.compareTo(minRefundProcessingThreshold) < 0;

        // Build and return RefundCalculation
        RefundCalculation refundCalculation = new RefundCalculation();
        refundCalculation.setTotalAmount(amountPaid);
        refundCalculation.setPgFee(pgFee);
        refundCalculation.setNetAmount(amountAfterPgFee);
        refundCalculation.setRefundTier(refundTier);
        refundCalculation.setEarlyRefundCutoffTime(earlyRefundCutoffTime);
        refundCalculation.setEarlyRefundCutoffMinutes(earlyRefundCutoffMinutes);
        refundCalculation.setRefundPercentage(refundPercentage);
        refundCalculation.setCalculatedRefundAmount(calculatedRefundAmount);
        refundCalculation.setMinRefundProcessingThreshold(minRefundProcessingThreshold);
        refundCalculation.setIsBelowMinRefundThreshold(isBelowMinRefundThreshold);
        if (isBelowMinRefundThreshold) {
            refundCalculation.setRefundAmount(BigDecimal.ZERO);
        } else {
            refundCalculation.setRefundAmount(calculatedRefundAmount);
        }
        return refundCalculation;
    }


}
