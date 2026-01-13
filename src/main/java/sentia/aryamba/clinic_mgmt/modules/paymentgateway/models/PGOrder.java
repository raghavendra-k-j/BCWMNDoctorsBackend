package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Domain output model representing a payment gateway order.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PGOrder {
    private String pgOrderId;
    private String receiptId;
    private PGOrderStatus status;

    private BigDecimal amount;
    private BigDecimal amountPaid;
    private BigDecimal amountDue;
}
