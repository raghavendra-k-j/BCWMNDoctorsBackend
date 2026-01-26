package sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.models;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Dto for accepting the payment from client
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NotNull
@Getter
@Setter
public class AcceptPaymentReconcileReq {

    @NotNull
    private Long facilityId;

    @NotNull
    private Long apptId;
}
