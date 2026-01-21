package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;

/**
 * Result DTO for the payment acceptance action.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApptAcceptPaymentAndConfirmResultDto {
    
    /*
     * Status of the payment acceptance action.
     */
    private ApptPaymentAcceptActionStatus status;

    /*
     * Payment entity.
     */
    private ApptPaymentEntity apptPaymentEntity;

    /*
     * Null if status != SUCCESS or not applicable
     */
    private ApptConfirmResultDto apptConfirmResultDto;
}
