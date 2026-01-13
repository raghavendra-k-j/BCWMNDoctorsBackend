package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for verifying payment signature from the payment gateway.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyPaymentSignatureReq {

    @NotBlank
    private String pgOrderId;

    @NotBlank
    private String pgPaymentId;

    @NotBlank
    private String pgSignature;
}