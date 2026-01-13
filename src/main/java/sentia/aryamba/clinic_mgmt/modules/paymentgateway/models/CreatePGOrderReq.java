package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.constants.PGConstants;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Domain request model for creating a payment gateway order.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class CreatePGOrderReq {

    @NotNull
    @Positive
    private BigDecimal amount;

    @NotBlank
    @Size(max = PGConstants.RECEIPT_NUMBER_MAX_LENGTH)
    private String receiptId;

    @Size(max = PGConstants.MAX_NO_ORDER_NOTES_LENGTH)
    private Map<String, String> notes;
}
