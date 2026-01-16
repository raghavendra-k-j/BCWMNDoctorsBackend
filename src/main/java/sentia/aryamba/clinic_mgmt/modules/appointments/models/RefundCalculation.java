package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundTier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Breakdown of refund calculation for UI display.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RefundCalculation {

    //#region Payment Info

    /**
     * Original amount paid by patient.
     */
    private BigDecimal amountPaid;

    /**
     * Payment gateway fee that was deducted.
     */
    private BigDecimal pgFee;

    /**
     * Amount after PG fee deduction: amountPaid - pgFeeDeducted.
     */
    private BigDecimal amountAfterPgFee;

    //#endregion

    //#region Refund Tier Info

    /**
     * EARLY or LATE based on timing.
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

    //#endregion

    //#region Calculated Amount

    /**
     * System-calculated refund: amountAfterPgFee × refundPercentage / 100.
     */
    private BigDecimal calculatedRefundAmount;

    //#endregion
}
