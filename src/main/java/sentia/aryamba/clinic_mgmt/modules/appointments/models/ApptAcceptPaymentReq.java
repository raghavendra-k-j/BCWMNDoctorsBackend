package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for appointment payment acceptance request from client side.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptAcceptPaymentReq {

    @JsonIgnore
    private Long apptId;

    @NotBlank
    private String pgOrderId;

    @NotBlank
    private String pgPaymentId;

    @NotBlank
    private String pgSignature;

}
