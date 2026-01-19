package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundTier;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCancellationWindow;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptRefundComputation;

@Service
@Validated
public class ApptCancelHelper {

    /**
     * Computes whether cancellation is allowed based on lead time.
     * Pure function with no side effects.
     *
     * @param cancellationLeadTimeMinutes Lead time in minutes required before appointment (must be >= 0)
     * @param apptStartsAt                Appointment start time
     * @param wrtDateTime                 Reference "now" time for comparison
     * @return ApptCancellationWindow with allowed status, deadline, and timing info
     */
    public ApptCancellationWindow computeCancellationWindow(
            @PositiveOrZero int cancellationLeadTimeMinutes,
            @NotNull LocalDateTime apptStartsAt,
            @NotNull LocalDateTime wrtDateTime
    ) {

        // No lead time restriction
        if (cancellationLeadTimeMinutes == 0) {
            return new ApptCancellationWindow(true, 0, null, wrtDateTime, null);
        }

        // Compute deadline and check
        LocalDateTime deadline = apptStartsAt.minusMinutes(cancellationLeadTimeMinutes);
        boolean allowed = !wrtDateTime.isAfter(deadline);

        return new ApptCancellationWindow(allowed, cancellationLeadTimeMinutes, deadline, wrtDateTime, null);
    }

    /**
     * Computes refund amount based on timing and configured percentages.
     * Pure function with no side effects.
     *
     * @param refundableAmount         Amount eligible for refund (must be > 0)
     * @param earlyRefundCutoffMinutes Minutes before appt start for early tier cutoff (>= 0)
     * @param earlyRefundPercentage    Refund percentage for early cancellation (0-100)
     * @param lateRefundPercentage     Refund percentage for late cancellation (0-100)
     * @param apptStartsAt             Appointment start time
     * @param wrtDateTime              Reference "now" time for tier determination
     */
    public ApptRefundComputation computeRefund(
            @NotNull @Positive BigDecimal refundableAmount,
            @PositiveOrZero int earlyRefundCutoffMinutes,
            @PositiveOrZero @Max(100) int earlyRefundPercentage,
            @PositiveOrZero @Max(100) int lateRefundPercentage,
            @NotNull LocalDateTime apptStartsAt,
            @NotNull LocalDateTime wrtDateTime
    ) {

        // Determine tier: EARLY if before cutoff, LATE otherwise
        LocalDateTime earlyCutoff = apptStartsAt.minusMinutes(earlyRefundCutoffMinutes);
        RefundTier tier = wrtDateTime.isBefore(earlyCutoff) ? RefundTier.EARLY : RefundTier.LATE;

        // Select percentage based on tier
        int percentage = (tier == RefundTier.EARLY) ? earlyRefundPercentage : lateRefundPercentage;

        // Calculate refund: (refundableAmount * percentage) / 100
        BigDecimal calculatedAmount = refundableAmount
                .multiply(BigDecimal.valueOf(percentage))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        return new ApptRefundComputation(wrtDateTime, tier, percentage, calculatedAmount);
    }
}

