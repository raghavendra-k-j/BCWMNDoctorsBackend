package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Request model for creating a refund.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreatePGRefundReq {

    /** Amount to refund in Rupees. If null, full refund is issued. */
    @Positive
    private BigDecimal amount;

    /** Optional notes for reference */
    private Map<String, String> notes;

    /** Optional receipt identifier */
    private String receipt;
}
