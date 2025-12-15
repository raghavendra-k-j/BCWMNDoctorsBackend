package sentia.aryamba.clinic_mgmt.modules.pg.models;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Request object for initiating a refund through the payment gateway.
 */
@Data
public class PGRefundReq {
    
    /**
     * The payment ID from the original payment transaction.
     * This is the Razorpay payment ID (pay_xxx format).
     */
    private String paymentId;
    
    /**
     * Amount to refund in rupees.
     */
    private BigDecimal amount;
    
    /**
     * Optional notes for the refund.
     */
    private String notes;
    
    /**
     * Internal receipt/reference ID for tracking.
     */
    private String receiptId;
}
