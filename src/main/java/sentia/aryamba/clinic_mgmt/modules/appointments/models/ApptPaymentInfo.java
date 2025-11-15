package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptPaymentInfo {
    private Long apptPaymentId;
    private String apptPaymentUid;
    private Long apptId;
    private ApptPaymentStatus status;
    private BigDecimal totalAmount;
    private String pgRefId;
}