package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Domain model representing a single payment transaction.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PGPayment {

    /** Payment gateway reference ID (e.g., pay_...) */
    private String pgPaymentRefId;

    /** Associated order ID */
    private String orderId;

    /** Total amount in Rupees */
    private BigDecimal amount;

    /** Current status of the payment */
    private PGPaymentStatus status;

    /** Payment method (card, upi, netbanking, etc.) */
    private String method;

    /** Refund status */
    private PGPaymentRefundStatus refundStatus;

    /** Processing fee in Rupees */
    private BigDecimal fee;

    /** Timestamp when the payment was created */
    private LocalDateTime createdAt;
}
