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
public interface PGOrderService {

    /**
     * Creates a new payment order.
     */
    PGOrder createOrder(@NotNull Long facilityId, @NotNull @Valid CreatePGOrderReq req);

    /**
     * Fetches order details by order ID.
     */
    PGOrder getOrderById(@NotNull Long facilityId, @NotBlank String orderId);

    /**
     * Fetches complete order details including all payment attempts.
     */
    PGOrderDetails getOrderDetails(@NotNull Long facilityId, @NotBlank String orderId);

    /**
     * Fetches all payments for a given order ID.
     */
    List<PGPayment> getPaymentsForOrder(@NotNull Long facilityId, @NotBlank String orderId);

    /**
     * Verifies the payment signature returned by the Checkout to ensure authenticity.
     */
    boolean verifyPaymentSignature(@NotNull Long facilityId, @NotBlank String pgOrderId, @NotBlank String pgPaymentId, @NotBlank String pgSignature);

    boolean verifyWebhookSignature(@NotNull Long facilityId, @NotBlank String payload, @NotBlank String signature);

    PGPayment capturePayment(@NotNull Long facilityId, @NotNull @Valid PGCapturePaymentReq req);

    PGPaymentDetails getPaymentDetails(@NotNull Long facilityId, @NotBlank String paymentId);
}