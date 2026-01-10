package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Domain model representing a refund transaction.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PGRefund {

    /** Refund gateway reference ID (e.g., rfnd_...) */
    private String pgRefundRefId;

    /** Associated payment ID */
    private String pgPaymentRefId;

    /** Refund amount in Rupees */
    private BigDecimal amount;

    /** Current status of the refund */
    private PGRefundStatus status;

    /** Timestamp when the refund was created */
    private LocalDateTime createdAt;
}
