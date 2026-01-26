package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.AppApptConfig;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.RefundCalculation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Calculates refund amounts and determines refund eligibility for appointment cancellations.
 * 
 * <p>Refund Tier Logic:
 * <ul>
 *   <li>FULL_REFUND - Payment was captured AFTER cancellation (100% refund)</li>
 *   <li>EARLY - Cancelled before early cutoff time (configurable percentage)</li>
 *   <li>LATE - Cancelled after early cutoff time (configurable percentage)</li>
 * </ul>
 * </p>
 * 
 * <p>Refund Formula: (amountPaid - pgFee) × (refundPercentage / 100)</p>
 * 
 * Code Review: COMPLETED
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class ApptCancellationRefundCalculator {

    private final ApptConfigHelper apptConfigHelper;
    private final AppApptConfig appApptConfig;

    //#region Refund Calculation

    /**
     * Calculates refund breakdown for cancellation preview and actual cancellation.
     * Returns detailed breakdown including tier, percentage, and calculated amounts.
     * Code Review: COMPLETED
     *
     * @param apptEntity        The appointment being cancelled
     * @param apptPaymentEntity The payment entity with amount and PG fee details
     * @param facilityId        Facility ID for configuration lookup
     * @param now               Current timestamp for tier determination
     * @return RefundCalculation with complete breakdown including eligibility
     */
    public RefundCalculation calculateRefundBreakdown(
            @NotNull ApptEntity apptEntity,
            @NotNull ApptPaymentEntity apptPaymentEntity,
            @NotNull Long facilityId,
            @NotNull LocalDateTime now
    ) {
        BigDecimal amountPaid = apptPaymentEntity.getTotalAmount();
        BigDecimal pgFee = apptPaymentEntity.getPgFee() != null ? apptPaymentEntity.getPgFee() : BigDecimal.ZERO;

        // Calculate net amount after PG fee deduction
        BigDecimal amountAfterPgFee = amountPaid.subtract(pgFee);
        validateAmountAfterPgFee(amountAfterPgFee, apptEntity.getApptId(), amountPaid, pgFee);

        // Determine refund tier based on timing and payment state
        int earlyCutoffMinutes = apptConfigHelper.getEarlyRefundCutoffMinutes(facilityId);
        LocalDateTime earlyRefundCutoff = apptEntity.getStartsAt().minusMinutes(earlyCutoffMinutes);
        RefundTier tier = determineRefundTier(apptPaymentEntity, earlyRefundCutoff, now);

        // Get and validate percentage for the determined tier
        int percentage = apptConfigHelper.getRefundPercentage(facilityId, tier);
        validateRefundPercentage(tier, percentage);

        // Calculate refund: (amountAfterPgFee × percentage) / 100
        BigDecimal calculatedAmount = calculateRefundAmount(amountAfterPgFee, percentage);

        // Build RefundCalculation with all fields
        RefundCalculation refundCalculation = new RefundCalculation();
        refundCalculation.setTotalAmount(amountPaid);
        refundCalculation.setPgFee(pgFee);
        refundCalculation.setNetAmount(amountAfterPgFee);
        refundCalculation.setRefundTier(tier);
        refundCalculation.setEarlyRefundCutoffTime(earlyRefundCutoff);
        refundCalculation.setEarlyRefundCutoffMinutes(earlyCutoffMinutes);
        refundCalculation.setRefundPercentage(percentage);
        refundCalculation.setCalculatedRefundAmount(calculatedAmount);

        // Check and set eligibility
        RefundEligibilityResult eligibility = checkRefundEligibility(calculatedAmount);
        refundCalculation.setEligibleForProcessing(eligibility.isEligible());
        refundCalculation.setIneligibleForProcessingReason(eligibility.ineligibleReason());

        return refundCalculation;
    }

    //#endregion


    //#region Tier Determination

    /**
     * Determines the refund tier based on payment state and cancellation timing.
     * Code Review: COMPLETED
     *
     * <p>Tier Determination Logic:
     * <ol>
     *   <li>FULL_REFUND - If payment was captured AFTER cancellation (race condition handling)</li>
     *   <li>EARLY - If current time is before early refund cutoff</li>
     *   <li>LATE - If current time is at or after early refund cutoff</li>
     * </ol>
     * </p>
     *
     * @param apptPaymentEntity Payment entity with post-cancel flag
     * @param earlyRefundCutoff Cutoff time that separates EARLY from LATE tier
     * @param now               Current time for comparison
     * @return The determined RefundTier
     */
    private RefundTier determineRefundTier(
            ApptPaymentEntity apptPaymentEntity,
            LocalDateTime earlyRefundCutoff,
            LocalDateTime now
    ) {
        // If payment was received after cancellation, full refund applies
        if (Boolean.TRUE.equals(apptPaymentEntity.getIsPaymentReceivedPostCancel())) {
            return RefundTier.FULL_REFUND;
        }

        // Determine tier based on timing relative to cutoff
        return now.isBefore(earlyRefundCutoff) ? RefundTier.EARLY : RefundTier.LATE;
    }

    //#endregion


    //#region Eligibility Check

    /**
     * Determines the refund eligibility status and reason.
     * Code Review: COMPLETED
     *
     * @param calculatedRefundAmount The calculated refund amount
     * @return RefundEligibilityResult with status and optional ineligible reason
     */
    public RefundEligibilityResult checkRefundEligibility(BigDecimal calculatedRefundAmount) {
        BigDecimal minRefundAmount = appApptConfig.getApptMinRefundAmt();

        // Check if refund amount is below minimum threshold
        if (calculatedRefundAmount.compareTo(minRefundAmount) < 0) {
            return new RefundEligibilityResult(
                    CancellationRefundStatus.INELIGIBLE,
                    RefundIneligibleReason.BELOW_MIN_AMOUNT
            );
        }

        // Eligible for refund processing
        return new RefundEligibilityResult(CancellationRefundStatus.CREATED, null);
    }

    //#endregion


    //#region Validation Helpers

    /**
     * Validates that amount after PG fee is non-negative.
     * Code Review: COMPLETED
     */
    private void validateAmountAfterPgFee(BigDecimal amountAfterPgFee, Long apptId, BigDecimal amountPaid, BigDecimal pgFee) {
        if (amountAfterPgFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new DataIntegrityException("appt_cancel_common_pg_fee_exceeds_amount: PG Fee cannot exceed Total Amount Paid")
                    .addDataItem("apptId", apptId)
                    .addDataItem("amountPaid", amountPaid)
                    .addDataItem("pgFee", pgFee);
        }
    }

    /**
     * Validates refund percentage is within valid range (0-100).
     * Code Review: COMPLETED
     */
    private void validateRefundPercentage(RefundTier tier, int percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new DataIntegrityException("appt_cancel_common_invalid_refund_percentage: Invalid Refund Percentage Configuration")
                    .addDataItem("tier", tier)
                    .addDataItem("percentage", percentage);
        }
    }

    //#endregion


    //#region Calculation Helpers

    /**
     * Calculates the refund amount using the formula: (netAmount × percentage) / 100
     * Code Review: COMPLETED
     */
    private BigDecimal calculateRefundAmount(BigDecimal amountAfterPgFee, int percentage) {
        return amountAfterPgFee
                .multiply(BigDecimal.valueOf(percentage))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    //#endregion


    //#region Inner Records

    /**
     * Result of refund eligibility check.
     * Code Review: COMPLETED
     *
     * @param status          The refund status (CREATED if eligible, INELIGIBLE otherwise)
     * @param ineligibleReason The reason for ineligibility, null if eligible
     */
    public record RefundEligibilityResult(
            CancellationRefundStatus status,
            RefundIneligibleReason ineligibleReason
    ) {
        public boolean isEligible() {
            return CancellationRefundStatus.CREATED.equals(status);
        }
    }

    //#endregion
}
