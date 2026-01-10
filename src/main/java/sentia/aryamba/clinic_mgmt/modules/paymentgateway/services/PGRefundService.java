package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services;

import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.CreatePGRefundReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGPaymentDetails;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGRefund;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * Interface defining payment gateway refund operations.
 */
@Validated
public interface PGRefundService {

    /**
     * Creates a refund for a payment.
     *
     * @param facilityId The facility ID
     * @param paymentId  The payment ID to refund
     * @param req        The refund request (null amount = full refund)
     * @return PGRefund containing the created refund details
     */
    PGRefund createRefund(@NotNull Long facilityId, @NotBlank String paymentId, @Validated CreatePGRefundReq req);

    /**
     * Fetches a refund by its ID.
     *
     * @param facilityId The facility ID
     * @param refundId   The refund ID
     * @return PGRefund containing refund details
     */
    PGRefund getRefundById(@NotNull Long facilityId, @NotBlank String refundId);

    /**
     * Fetches all refunds for a payment.
     *
     * @param facilityId The facility ID
     * @param paymentId  The payment ID
     * @return List of PGRefund for the payment
     */
    List<PGRefund> getRefundsForPayment(@NotNull Long facilityId, @NotBlank String paymentId);

    /**
     * Fetches payment details including all refunds.
     *
     * @param facilityId The facility ID
     * @param paymentId  The payment ID
     * @return PGPaymentDetails containing payment and refunds
     */
    PGPaymentDetails getPaymentDetails(@NotNull Long facilityId, @NotBlank String paymentId);
}
