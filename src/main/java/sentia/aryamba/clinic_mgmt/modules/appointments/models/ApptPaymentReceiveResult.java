package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;

/**
 * Result DTO for the payment receive action.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApptPaymentReceiveResult {

    public enum ReceiveStatus {
        SUCCESS,
        REQUIRES_MANUAL_REVIEW
    }

    /**
     * Status of the payment receive action.
     */
    private ReceiveStatus receiveStatus;

    /**
     * Payment entity.
     */
    private ApptPaymentEntity apptPaymentEntity;

    /**
     * Null if status != SUCCESS or not applicable
     */
    private ApptConfirmResultDto apptConfirmResultDto;
}
