package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptRefundPolicy;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CancellationReasonInfo {
    private String reasonCode;
    private String label;
    private ApptRefundPolicy refundPolicy;
}
