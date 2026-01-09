package sentia.aryamba.clinic_mgmt.modules.pg.models;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Domain data model representing payment gateway order details.
 */
@Data
@Builder
public class PGOrderDetails {
    private String pgRefId;
    private String receiptId;
    private String status;
    private BigDecimal amount;
    private BigDecimal amountPaid;
    private BigDecimal amountDue;
}