package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for capturing appointment payment details.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaptureApptPaymentReq {

    /**
     * The unique order identifier from the payment gateway.
     */
    @NotBlank
    private String pgOrderId;

    /**
     * The unique payment identifier from the payment gateway.
     */
    @NotBlank
    private String pgPaymentId;

    /**
     * The cryptographic signature verifying the payment authenticity.
     */
    @NotBlank
    private String pgSignature;
}
