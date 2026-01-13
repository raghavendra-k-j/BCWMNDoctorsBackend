package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
     * The appointment id for which the payment is being captured.
     */
    @NotNull
    private Long apptId;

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
