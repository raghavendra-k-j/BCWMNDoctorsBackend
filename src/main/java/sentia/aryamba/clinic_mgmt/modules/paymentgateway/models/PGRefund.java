package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Domain model representing a refund transaction.
 * Code Review: COMPLETED
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PGRefund {
    private String pgRefundId;
    private String pgPaymentId;
    private BigDecimal amount;
    private PGRefundStatus status;
}
