package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;

/**
 * Dto representing payment details related to appointment cancellation preview.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NotNull
@Getter
@Setter
public class CancellationPaymentPreview {

    private ApptPaymentStatus paymentStatus;

    /**
     * Complete refund calculation breakdown including eligibility status.
     * Null if cancellation is not allowed or if no payment was made.
     * See {@link RefundCalculation} for more details.
     */
    private RefundCalculation refundCalculation;

}
