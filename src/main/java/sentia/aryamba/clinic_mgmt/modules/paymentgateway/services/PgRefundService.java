package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.CreatePgRefundReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgRefund;

import java.util.List;

/**
 * Interface defining payment gateway refund operations.
 */
@Validated
public interface PgRefundService {

    /**
     * Creates a refund for a payment.
     */
    PgRefund createRefund(@NotNull Long facilityId, @Valid @NotNull CreatePgRefundReq req);

    /**
     * Fetches a refund by its ID.
     */
    PgRefund getRefundById(@NotNull Long facilityId, @NotBlank String refundId);

    /**
     * Fetches all refunds for a payment.
     */
    List<PgRefund> getRefundsForPayment(@NotNull Long facilityId, @NotBlank String paymentId);
}