package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.config.AppPgConfig;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Request model for creating a refund.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CreatePgRefundReq {

    @NotBlank
    private String pgPaymentId;

    @NotNull
    @Positive
    private BigDecimal amount;

    @NotBlank
    @Size(max = AppPgConfig.RECEIPT_NUMBER_MAX_LENGTH)
    private String receipt;

    @Size(max = AppPgConfig.ORDER_NOTES_MAX_ITEMS)
    private Map<String, String> notes;
}
