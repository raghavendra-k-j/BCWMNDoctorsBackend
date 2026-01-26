package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Domain model representing a single payment transaction.
 * Code Review: COMPLETED
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PgPayment {

    private String pgPaymentId;
    private String pgOrderId;

    private BigDecimal amount;
    private boolean captured;
    private PgPaymentStatus status;
    private String method;

    private BigDecimal amountRefunded;
    private PgPaymentRefundStatus refundStatus;


    private BigDecimal fee;
}
