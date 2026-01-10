package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGOrderDetails;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGPayment;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.VerifyPaymentSignatureReq;

import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.constants.PGConstants;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.exceptions.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.CreatePGOrderReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGOrder;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGOrderService;

/**
 * Razorpay implementation of PGOrderService.
 * <p>
 * Handles order creation and fetching via Razorpay API.
 * All input amounts are in Rupees, converted to paise internally.
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class RazorpayPGOrderService implements PGOrderService {

    private final RazorpayHelper razorpayHelper;
    private final PGConfigHelper pgConfigHelper;

    /**
     * Creates a payment order at Razorpay for the given facility and request
     * details.
     */
    @Override
    public PGOrder createOrder(Long facilityId, CreatePGOrderReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        // Validate amount before proceeding
        validateOrderAmount(req.getAmount());

        // Client creation handles its own exceptions (e.g. invalid keys)
        RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);

        try {
            // Building request and creating order at Razorpay
            JSONObject orderRequest = buildOrderRequest(req);
            Order order = razorpayClient.orders.create(orderRequest);
            return razorpayHelper.toPGOrder(order);
        } catch (RazorpayException rpe) {
            log.error("Razorpay order creation failed for facilityId: {}", facilityId, rpe);
            PaymentGatewayException ex = new PaymentGatewayException("Failed to create Razorpay order");
            ex.setErrorCode(PaymentGatewayException.PG_ORDER_CREATION_FAILED);
            ex.setTitle("Payment processing error");
            ex.setDetail("Unable to create payment order. Please try again.");
            ex.setSeverity(Severity.CRITICAL);
            ex.setCause(rpe);
            throw ex;
        } catch (Exception e) {
            log.error("Unexpected error while creating Razorpay order for facilityId: {}", facilityId, e);
            PaymentGatewayException ex = new PaymentGatewayException("Unexpected error during Razorpay order creation");
            ex.setErrorCode(PaymentGatewayException.PG_ORDER_CREATION_FAILED);
            ex.setTitle("Payment processing error");
            ex.setDetail("Unable to create payment order. Please try again.");
            ex.setSeverity(Severity.CRITICAL);
            ex.setCause(e);
            throw ex;
        }
    }

    /**
     * Retrieves the details of a specific payment order from Razorpay.
     */
    @Override
    public PGOrder getOrderById(Long facilityId, String orderId) {
        try {
            // Client creation handles its own exceptions
            RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);

            // Fetching and converting the order
            Order order = razorpayClient.orders.fetch(orderId);
            return razorpayHelper.toPGOrder(order);

        } catch (RazorpayException rpe) {
            log.error("Error fetching order from Razorpay - facilityId: {}, orderId: {}", facilityId, orderId, rpe);
            PaymentGatewayException ex = new PaymentGatewayException("Failed to fetch order from Razorpay");
            ex.setSeverity(Severity.CRITICAL);
            ex.addDataItem("facilityId", facilityId);
            ex.addDataItem("orderId", orderId);
            ex.setCause(rpe);
            throw ex;
        }
    }

    /**
     * Retrieves the complete details of a specific payment order, including payment attempts.
     */
    @Override
    public PGOrderDetails getOrderDetails(Long facilityId, String orderId) {
        try {
            RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);

            // Fetching order details
            Order order = razorpayClient.orders.fetch(orderId);
            PGOrder pgOrder = razorpayHelper.toPGOrder(order);

            // Fetching and converting payment details
            List<PGPayment> pgPayments = fetchAndMapPayments(razorpayClient, orderId);

            return PGOrderDetails.builder()
                    .order(pgOrder)
                    .payments(pgPayments)
                    .build();

        } catch (RazorpayException rpe) {
            log.error("Error fetching order details from Razorpay - facilityId: {}, orderId: {}", facilityId, orderId, rpe);
            PaymentGatewayException ex = new PaymentGatewayException("Failed to fetch order details from Razorpay");
            ex.setSeverity(Severity.CRITICAL);
            ex.addDataItem("facilityId", facilityId);
            ex.addDataItem("orderId", orderId);
            ex.setCause(rpe);
            throw ex;
        }
    }

    /**
     * Fetches all payments for a given order ID.
     */
    @Override
    public List<PGPayment> getPaymentsForOrder(Long facilityId, String orderId) {
        try {
            RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);
            return fetchAndMapPayments(razorpayClient, orderId);
        } catch (RazorpayException rpe) {
            log.error("Error fetching payments from Razorpay - facilityId: {}, orderId: {}", facilityId, orderId, rpe);
            PaymentGatewayException ex = new PaymentGatewayException("Failed to fetch payments from Razorpay");
            ex.setSeverity(Severity.CRITICAL);
            ex.addDataItem("facilityId", facilityId);
            ex.addDataItem("orderId", orderId);
            ex.setCause(rpe);
            throw ex;
        }
    }

    /**
     * Verifies the payment signature returned by the Checkout to ensure the payment is authentic.
     */
    @Override
    public boolean verifyPaymentSignature(Long facilityId, VerifyPaymentSignatureReq req) {
        try {
            // Retrieve the key secret for signature verification
            String keySecret = pgConfigHelper.getRazorpaySecret(facilityId);

            // Build the options object as required by Razorpay SDK
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", req.getOrderId());
            options.put("razorpay_payment_id", req.getPaymentId());
            options.put("razorpay_signature", req.getSignature());

            // Verify using Razorpay SDK utility
            return Utils.verifyPaymentSignature(options, keySecret);

        } catch (RazorpayException e) {
            return false;
        }
    }

    /**
     * Fetches payments from Razorpay and converts them to domain models.
     */
    private List<PGPayment> fetchAndMapPayments(RazorpayClient client, String orderId) throws RazorpayException {
        List<PGPayment> pgPayments = new ArrayList<>();
        
        // Razorpay API: GET /orders/{id}/payments
        List<com.razorpay.Payment> payments = client.orders.fetchPayments(orderId);
        
        if (payments != null) {
            for (com.razorpay.Payment payment : payments) {
                // Convert to intermediate DTO then to domain model
                RazorpayPayment rzpPayment = razorpayHelper.toRazorpayPayment(payment);
                PGPayment pgPayment = razorpayHelper.toPGPayment(rzpPayment, orderId);
                pgPayments.add(pgPayment);
            }
        }
        return pgPayments;
    }

    // #region Private Helpers

    /**
     * Constructs the Razorpay JSON request payload for creating an order.
     */
    private JSONObject buildOrderRequest(CreatePGOrderReq req) {
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", razorpayHelper.toPaise(req.getAmount()));
        orderRequest.put("currency", PGConstants.CURRENCY_INR);
        orderRequest.put("receipt", req.getReceiptId());
        Map<String, String> notes = req.getNotes();
        if (!CollectionUtils.isEmpty(notes)) {
            orderRequest.put("notes", new JSONObject(notes));
        }
        return orderRequest;
    }

    /**
     * Validates that the order amount is within the allowed range.
     */
    private void validateOrderAmount(@NotNull @Positive BigDecimal amount) {
        if (amount.compareTo(PGConstants.MIN_PG_AMOUNT) < 0 || amount.compareTo(PGConstants.MAX_PG_AMOUNT) > 0) {
            PaymentGatewayException ex = new PaymentGatewayException("Invalid order amount: " + amount);
            ex.setErrorCode(PaymentGatewayException.PG_INVALID_AMOUNT);
            ex.setTitle("Invalid Amount");
            ex.setDetail(String.format("Amount must be between %s and %s", PGConstants.MIN_PG_AMOUNT, PGConstants.MAX_PG_AMOUNT));
            ex.setSeverity(Severity.WARNING);
            throw ex;
        }
    }

    // #endregion
}

