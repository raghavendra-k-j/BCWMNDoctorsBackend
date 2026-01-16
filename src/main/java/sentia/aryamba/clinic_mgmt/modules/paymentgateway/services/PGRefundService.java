package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.CreatePGRefundReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGRefund;

import java.util.List;

/**
 * Interface defining payment gateway refund operations.
 */
@Validated
public interface PGRefundService {

    /**
     * Creates a refund for a payment.
     */
    PGRefund createRefund(@NotNull Long facilityId, @Valid @NotNull CreatePGRefundReq req);

    /**
     * Fetches a refund by its ID.
     */
    PGRefund getRefundById(@NotNull Long facilityId, @NotBlank String refundId);

    /**
     * Fetches all refunds for a payment.
     */
    List<PGRefund> getRefundsForPayment(@NotNull Long facilityId, @NotBlank String paymentId);
}