package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.*;

import java.math.BigDecimal;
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
     * If the order does not exist, throws an exception.
     * Code Review: COMPLETED
     */
    PgOrderDetails getOrderDetails(@NotNull Long facilityId, @NotBlank String orderId);

    /**
     * Fetches all payments for a given order ID.
     */
    List<PgPayment> getPaymentsForOrder(@NotNull Long facilityId, @NotBlank String orderId);

    /**
     * Verifies the payment signature returned by the Checkout to ensure authenticity.
     * Code Review: COMPLETED
     */
    boolean verifyPaymentSignature(
            @NotNull Long facilityId,
            @NotBlank String pgOrderId,
            @NotBlank String pgPaymentId,
            @NotBlank String pgSignature
    );


    /**
     * Verifies the webhook signature to ensure the webhook event is authentic.
     * Code Review: COMPLETED
     */
    boolean verifyWebhookSignature(
            @NotNull Long facilityId,
            @NotBlank String payload,
            @NotBlank String signature
    );

    /**
     * Captures a payment for the given order and payment IDs.
     * Code Review: COMPLETED
     */
    PgPayment capturePayment(@NotNull Long facilityId, @NotBlank String pgOrderId, @NotBlank String pgPaymentId, @NotNull BigDecimal amount);

    PgPaymentDetails getPaymentDetails(@NotNull Long facilityId, @NotBlank String paymentId);
}