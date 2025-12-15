package sentia.aryamba.clinic_mgmt.modules.pg.models;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Response object from payment gateway refund API.
 */
@Data
@Builder
public class PGRefundRes {
    
    /**
     * Whether the refund request was accepted by the PG.
     * Note: This doesn't mean the refund is complete, just that it was accepted.
     */
    private boolean accepted;
    
    /**
     * The refund ID from the payment gateway.
     * Used to track refund status.
     */
    private String refundId;
    
    /**
     * Status from the payment gateway.
     * Possible values: "pending", "processed", "failed"
     */
    private String status;
    
    /**
     * Amount that was refunded.
     */
    private BigDecimal amount;
    
    /**
     * Error message if the refund failed.
     */
    private String errorMessage;
    
    /**
     * Raw JSON response from PG for debugging.
     */
    private String rawResponse;
    
    public boolean isSuccess() {
        return accepted && (status == null || !status.equalsIgnoreCase("failed"));
    }
    
    public boolean isFailed() {
        return !accepted || "failed".equalsIgnoreCase(status);
    }
}
