package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundTier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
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
     * Calculated as appointment start time minus earlyRefundCutoffMinutes.
     * Example: If appointment starts at Jan 10, 2026 10:00 AM and cutoff is 24h(1440 minutes),
     * the earlyRefundCutoffTime will be Jan 10, 2026 10:00 AM - 24h = Jan 9, 2026 10:00 AM.
     */
    private LocalDateTime earlyRefundCutoffTime;

    /**
     * Cutoff in minutes before appointment.
     * Example: 24h = 1440 minutes.
     */
    private Integer earlyRefundCutoffMinutes;

    /**
     * Percentage applied for this tier (0-100).
     */
    private Integer refundPercentage;

    /**
     * Calculated refund amount based on tier and percentage.
     */
    private BigDecimal calculatedRefundAmount;


    /**
     * Minimum amount required to process the refund, Or refund will be not be processed.
     */
    private BigDecimal minRefundProcessingThreshold;


    /**
     * Computed flag indicating if calculated refund is below the minimum threshold.
     */
    private Boolean isBelowMinRefundThreshold;

    /**
     * Final refund amount to be processed.
     */
    private BigDecimal refundAmount;

}
