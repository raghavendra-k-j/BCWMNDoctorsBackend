package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;

import java.math.BigDecimal;

/**
 * Dto representing payment details related to appointment cancellation preview.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
@Builder
public class CancellationPaymentPreview {

    private ApptPaymentStatus apptPaymentStatus;
    private Boolean isPaymentReceived;
    private Boolean isPaymentApproved;
    private BigDecimal totalAmount;
    private BigDecimal pgFee;
    private BigDecimal netAmount;

    /**
     * Complete refund calculation breakdown including eligibility status.
     * Null if cancellation is not allowed or if no payment was made.
     */
    private RefundCalculation refundCalculation;

}
