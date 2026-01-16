package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Domain model representing a single payment transaction.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PGPayment {

    private String pgPaymentRefId;
    private String pgOrderId;

    private BigDecimal amount;
    private PGPaymentStatus status;
    private String method;

    private BigDecimal amountRefunded;
    private PGPaymentRefundStatus refundStatus;

    private BigDecimal fee;
}
