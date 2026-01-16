package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;

import java.time.LocalDateTime;

/**
 * Context information for appointment cancellation preview.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ApptCancellationPreview {

    private Long apptId;
    private ApptStatus apptStatus;
    private LocalDateTime apptStartsAt;

    private boolean isFreeAppointment;
    private boolean isPaymentDone;
    private boolean canStaffEditRefundAmount;

    private ApptCancellationWindow cancellationWindow;

    /**
     * Null if cancellation is not allowed or if no payment was made.
     */
    private RefundCalculation refundCalculation;

}