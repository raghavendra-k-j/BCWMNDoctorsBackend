package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundTier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Dto representing the refund calculation details for an appointment cancellation.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder
public class RefundCalculation {

    /**
     * EARLY, LATE, or FULL_REFUND based on timing and payment state.
     */
    private RefundTier refundTier;

    /**
     * Cutoff in minutes before appointment.
     * Example: 24h = 1440 minutes.
     */
    private Integer earlyRefundCutoffMinutes;

    /**
     * Time that separates EARLY from LATE tier.
     * Example: If appointment is at Jan 10, 2024, 10:00 AM and earlyRefundCutoffMinutes is 24h,
     * then earlyRefundCutoffTime = Jan 9, 2024, 10:00 AM.
     */
    private LocalDateTime earlyRefundCutoffTime;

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
     * If isBelowMinRefundThreshold is true, this will be zero.
     */
    private BigDecimal refundAmount;

    /**
     * Policy details used for this calculation.
     */
    private PolicyInfo policyInfo;

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Builder
    public static class PolicyInfo {
        private Integer earlyPercentage;
        private Integer latePercentage;
        private Integer earlyRefundCutoffMinutes;
    }
}
