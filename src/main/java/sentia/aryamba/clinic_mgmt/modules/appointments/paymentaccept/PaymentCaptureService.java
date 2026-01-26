package sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.exceptions.PaymentUnknowException;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.exceptions.RefundExistsBeforeAcceptException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgOrderDetails;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgPayment;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgPaymentRefundStatus;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgOrderService;

import java.math.BigDecimal;

/**
 * Manages the final capture of authorized payments through the integrated Payment Gateway.
 * Code Review: COMPLETED
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class PaymentCaptureService {

    private final PgOrderService pgOrderService;

    /**
     * Orchestrates payment capture with idempotent check against the gateway
     * Code Review: COMPLETED
     */
    public PgPayment captureForTentativeAppt(@NotNull Long facilityId, @NotNull PgPayment pgPayment)
            throws RefundExistsBeforeAcceptException, PaymentUnknowException {

        // Return immediately if local state indicates already captured
        if (pgPayment.isCaptured()) {
            return buildSuccessResponseForCaptureForTentativeAppt(pgPayment);
        }

        String pgOrderId = pgPayment.getPgOrderId();
        String pgPaymentId = pgPayment.getPgPaymentId();
        BigDecimal amount = pgPayment.getAmount();
        PgPayment capturedPgPayment;

        try {
            capturedPgPayment = pgOrderService.capturePayment(facilityId, pgOrderId, pgPaymentId, amount);
            return buildSuccessResponseForCaptureForTentativeAppt(capturedPgPayment);
        } catch (Exception e) {
            // Verify status with gateway to handle network timeouts or race conditions
            PgOrderDetails pgOrderDetails = pgOrderService.getOrderDetails(facilityId, pgOrderId);
            PgPayment successPayment = pgOrderDetails.getSuccessfulPayment();

            // Check if specific payment ID matches the successful capture in PG
            if (successPayment != null && successPayment.isCaptured() && pgPaymentId.equals(successPayment.getPgPaymentId())) {
                return buildSuccessResponseForCaptureForTentativeAppt(successPayment);
            }

            String errorMessage = String.format("Failed to capture payment id %s for order id %s: %s",
                    pgPaymentId, pgOrderId, e.getMessage());
            throw new PaymentUnknowException(errorMessage);
        }
    }

    /**
     * Validates that no refund activity exists before finalizing the capture.
     * Code Review: COMPLETED
     */
    private PgPayment buildSuccessResponseForCaptureForTentativeAppt(PgPayment pgPayment) throws RefundExistsBeforeAcceptException {
        PgPaymentRefundStatus pgPaymentRefundStatus = pgPayment.getRefundStatus();

        if (PgPaymentRefundStatus.NONE.equals(pgPaymentRefundStatus)) {
            return pgPayment;
        }

        String errorMessage = String.format("Payment id %s has refund status %s before capture",
                pgPayment.getPgPaymentId(), pgPaymentRefundStatus);
        throw new RefundExistsBeforeAcceptException(errorMessage);
    }

}