package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.*;

import java.util.List;

/**
 * Interface defining payment gateway order operations.
 */
@Validated
public interface PgOrderService {

    /**
     * Creates a new payment order.
     */
    PgOrder createOrder(@NotNull Long facilityId, @NotNull @Valid CreatePgOrderReq req);

    /**
     * Fetches order details by order ID.
     */
    PgOrder getOrderById(@NotNull Long facilityId, @NotBlank String orderId);

    /**
     * Fetches complete order details including all payment attempts.
     */
    PgOrderDetails getOrderDetails(@NotNull Long facilityId, @NotBlank String orderId);

    /**
     * Fetches all payments for a given order ID.
     */
    List<PgPayment> getPaymentsForOrder(@NotNull Long facilityId, @NotBlank String orderId);

    /**
     * Verifies the payment signature returned by the Checkout to ensure authenticity.
     */
    boolean verifyPaymentSignature(@NotNull Long facilityId, @NotBlank String pgOrderId, @NotBlank String pgPaymentId, @NotBlank String pgSignature);

    boolean verifyWebhookSignature(@NotNull Long facilityId, @NotBlank String payload, @NotBlank String signature);

    PgPayment capturePayment(@NotNull Long facilityId, @NotNull @Valid PgCapturePaymentReq req);

    PgPaymentDetails getPaymentDetails(@NotNull Long facilityId, @NotBlank String paymentId);
}