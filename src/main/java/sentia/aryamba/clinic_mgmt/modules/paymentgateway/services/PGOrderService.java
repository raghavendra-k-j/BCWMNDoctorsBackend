package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services;

import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.CreatePGOrderReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGOrder;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGOrderDetails;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGPayment;
import java.util.List;

/**
 * Interface defining payment gateway order operations.
 */
@Validated
public interface PGOrderService {

    /**
     * Creates a new payment order.
     *
     * @param facilityId The facility ID for which the order is created
     * @param req        The order creation request
     * @return PGOrder containing the created order details
     */
    PGOrder createOrder(@NotNull Long facilityId, @NotNull @Validated CreatePGOrderReq req);

    /**
     * Fetches order details by order ID.
     *
     * @param facilityId The facility ID for which to fetch the order
     * @param orderId    The payment gateway order ID
     * @return PGOrder containing the order details
     */
    PGOrder getOrderById(@NotNull Long facilityId, @NotBlank String orderId);

    /**
     * Fetches complete order details including all payment attempts.
     *
     * @param facilityId The facility ID
     * @param orderId    The order ID
     * @return PGOrderDetails containing order and payment list
     */
    PGOrderDetails getOrderDetails(@NotNull Long facilityId, @NotBlank String orderId);

    /**
     * Fetches all payments for a given order ID.
     *
     * @param facilityId The facility ID
     * @param orderId    The order ID
     * @return List of PGPayment for the order
     */
    List<PGPayment> getPaymentsForOrder(@NotNull Long facilityId, @NotBlank String orderId);
}