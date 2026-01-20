package sentia.aryamba.clinic_mgmt.modules.appointments.models;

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
    private Long apptId;
    private String pgOrderId;
    private String pgPaymentId;
    private String pgSignature;
}
