package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptPaymentSyncResult {
    private ApptStatus apptStatus;
    private ApptPaymentStatus apptPaymentStatus;
    private Boolean isUserPaid;
    private Boolean isBusinessAccepted;
    private Boolean isReceivedAfterCancellation;
}