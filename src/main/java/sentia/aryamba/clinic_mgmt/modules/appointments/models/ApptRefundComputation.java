package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundTier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Result of pure refund computation.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApptRefundComputation {

    /** The reference "now" time used for tier determination. */
    private LocalDateTime wrtDateTime;

    /** Applied refund tier: EARLY or LATE. */
    private RefundTier refundTier;

    /** Applied refund percentage (0-100). */
    private int refundPercentage;

    /** Calculated refund amount. */
    private BigDecimal calculatedRefundAmount;
}
