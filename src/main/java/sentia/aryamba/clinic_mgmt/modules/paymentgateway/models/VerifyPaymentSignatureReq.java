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

    /**
     * The payment gateway order ID (retrieved from our database, e.g., ApptPaymentEntity.pgRefId).
     */
    @NotBlank
    private String orderId;

    /**
     * The payment ID returned by the Checkout (razorpay_payment_id).
     */
    @NotBlank
    private String paymentId;

    /**
     * The signature returned by the Checkout (razorpay_signature).
     */
    @NotBlank
    private String signature;
}
