package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Domain output model representing a payment gateway order.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PgOrder {
    private String pgOrderId;
    private String receiptId;
    private PgOrderStatus status;
    private BigDecimal amount;
    private BigDecimal amountPaid;
}
