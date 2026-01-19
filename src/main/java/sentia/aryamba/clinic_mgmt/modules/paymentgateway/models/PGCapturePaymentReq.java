package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Domain model for capturing payment from the payment gateway.
 * Code Review: COMPLETED
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PGCapturePaymentReq {

    @NotBlank
    private String pgOrderId;

    @NotBlank
    private String pgPaymentId;

    @NotNull
    @Positive
    private BigDecimal amount;
}
