package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Domain output model representing a payment gateway order (gateway-agnostic).
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PGOrder {

    /** Payment gateway reference ID*/
    private String pgRefId;

    /** Receipt identifier */
    private String receiptId;

    /** Order status */
    private PGOrderStatus status;

    /** Total amount in rupees */
    private BigDecimal amount;

    /** Amount paid in rupees */
    private BigDecimal amountPaid;

    /** Remaining amount due in rupees */
    private BigDecimal amountDue;

    /** Creation date and time */
    private LocalDateTime createdAt;
}
