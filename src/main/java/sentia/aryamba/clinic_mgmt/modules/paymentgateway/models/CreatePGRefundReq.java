package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.constants.PGConstants;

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

    @NotBlank
    private String pgPaymentId;

    @NotNull
    @Positive
    private BigDecimal amount;

    @NotBlank
    @Size(max = PGConstants.RECEIPT_NUMBER_MAX_LENGTH)
    private String receipt;

    @Size(max = PGConstants.MAX_NO_ORDER_NOTES_LENGTH)
    private Map<String, String> notes;
}
