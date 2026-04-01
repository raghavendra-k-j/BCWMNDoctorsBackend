package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.CancellationRefundStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundIneligibleReason;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundMode;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundTier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class ApptRefundInfo {
    private RefundTier refundTier;
    private Integer refundPercentage;
    private BigDecimal calculatedRefundAmount;
    private BigDecimal refundAmount;
    private CancellationRefundStatus refundStatus;
    private RefundIneligibleReason ineligibleReason;
    private RefundMode refundMode;
    private String pgRefundId;
    private LocalDateTime refundedAt;
    private Boolean pgFeeAbsorbed;
}