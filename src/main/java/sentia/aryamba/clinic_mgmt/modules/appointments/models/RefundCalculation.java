package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundIneligibleReason;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundTier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Complete breakdown of refund calculation for cancellation preview and processing.
 * Includes payment info, tier determination, calculated amounts, and eligibility status.
 * If no payment was received, this object must not be created.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RefundCalculation {

    /**
     * Original amount paid by patient for the appointment.
     * Even if the payment is captured after post-cancellation, this reflects the amount paid.
     */
    private BigDecimal totalAmount;

    /**
     * Payment gateway fee that was deducted.
     */
    private BigDecimal pgFee;

    /**
     * Amount after Pg fee deduction: amountPaid - pgFeeDeducted.
     */
    private BigDecimal netAmount;

    /**
     * EARLY, LATE, or FULL_REFUND based on timing and payment state.
     */
    private RefundTier refundTier;

    /**
     * Time that separates EARLY from LATE tier.
     */
    private LocalDateTime earlyRefundCutoffTime;

    /**
     * Cutoff in minutes before appointment.
     */
    private int earlyRefundCutoffMinutes;

    /**
     * Percentage applied for this tier (0-100).
     */
    private int refundPercentage;

    /**
     * System-calculated refund
     * see {@link sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptCancellationRefundCalculator} for calculation details.
     */
    private BigDecimal calculatedRefundAmount;

    /**
     * True if refund amount is above minimum threshold and eligible for processing.
     * False if refund is ineligible (e.g., below minimum amount).
     */
    private boolean isEligibleForProcessing;

    /**
     * Reason for refund ineligibility if isEligibleForProcessing is false.
     * Null if refund is eligible.
     */
    private RefundIneligibleReason ineligibleForProcessingReason;

    //#endregion
}

