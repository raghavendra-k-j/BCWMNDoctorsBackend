package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApptRefundPolicy {
    private ApptRefundPolicyType type;
    private Integer refundPercentage;
    private Boolean absorbPgFee;
}
