package sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.AcceptPaymentService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgPayment;

/**
 * Result of calling
 * {@link AcceptPaymentService#accept(Long)}}
 * after appointment was cancelled and successfully payment exists in Pg
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AcceptPaymentPostCancelStateResult extends AcceptPaymentResult {
    private Status status;
    private PgPayment pgPayment;

    public static enum Status {
        APPROVED, RECEIVED
    }
}
