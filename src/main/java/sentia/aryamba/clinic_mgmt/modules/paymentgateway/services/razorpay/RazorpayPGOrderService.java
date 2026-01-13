package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.razorpay.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.constants.PGConstants;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.exceptions.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.*;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGOrderService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Razorpay implementation of PGOrderService.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class RazorpayPGOrderService implements PGOrderService {

    private final RazorpayHelper razorpayHelper;
    private final PGConfigHelper pgConfigHelper;

    //#region Create Order

    /**
     * Creates a payment order at Razorpay
     */
    @Override
    public PGOrder createOrder(@NotNull Long facilityId, @Valid @NotNull CreatePGOrderReq req) {
        StringTrimmer.trimAllStringsToNull(req);
        validateOrderAmount(req.getAmount());

        RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);

        try {
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", razorpayHelper.toPaise(req.getAmount()));
            orderRequest.put("currency", PGConstants.CURRENCY_INR);
            orderRequest.put("receipt", req.getReceiptId());
            if (!CollectionUtils.isEmpty(req.getNotes())) {
                orderRequest.put("notes", new JSONObject(req.getNotes()));
            }
            Order order = razorpayClient.orders.create(orderRequest);
            return razorpayHelper.toPGOrder(razorpayHelper.toRazorpayOrder(order));
        } catch (Exception e) {
            String errorType = (e instanceof RazorpayException) ? "Razorpay" : "Unexpected";
            log.error("{} order creation failed for facilityId: {}", errorType, facilityId, e);
            throw buildOrderCreateException(facilityId, req, e);
        }
    }

    private PaymentGatewayException buildOrderCreateException(Long facilityId, CreatePGOrderReq req, Exception e) {
        PaymentGatewayException ex = new PaymentGatewayException("Failed to create Razorpay order");
        ex.setErrorCode(PaymentGatewayException.PG_CREATE_ORDER_FAILED);
        ex.setTitle("Payment processing error");
        ex.setDetail("Unable to create payment order. Please try again.");
        ex.addDataItem("facilityId", facilityId);
        ex.addDataItem("amount", req.getAmount());
        ex.addDataItem("receiptId", req.getReceiptId());
        ex.setSeverity(Severity.CRITICAL);
        ex.setCause(e);
        return ex;
    }

    /**
     * Validates that the order amount is within the allowed range.
     */
    private void validateOrderAmount(@NotNull @Positive BigDecimal amount) {
        if (amount.compareTo(PGConstants.MIN_PG_AMOUNT) < 0 || amount.compareTo(PGConstants.MAX_PG_AMOUNT) > 0) {
            PaymentGatewayException ex = new PaymentGatewayException("Invalid order amount: " + amount);
            ex.setErrorCode(PaymentGatewayException.PG_CREATE_ORDER_INVALID_AMOUNT);
            ex.setTitle("Invalid Amount");
            ex.setDetail(String.format("Amount must be between %s and %s", PGConstants.MIN_PG_AMOUNT, PGConstants.MAX_PG_AMOUNT));
            ex.setSeverity(Severity.WARNING);
            throw ex;
        }
    }
    //#endregion


    //#region Get Order By ID

    /**
     * Retrieves the details of a specific payment order from Razorpay.
     */
    @Override
    public PGOrder getOrderById(@NotNull Long facilityId, @NotBlank String orderId) {
        try {
            RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);
            Order order = razorpayClient.orders.fetch(orderId);
            return razorpayHelper.toPGOrder(razorpayHelper.toRazorpayOrder(order));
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
    //#endregion


    //#region Get Order Details

    /**
     * Retrieves the complete details of a specific order, including payment attempts.
     */
    @Override
    public PGOrderDetails getOrderDetails(@NotNull Long facilityId, @NotBlank String orderId) {
        try {
            RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);

            // Fetching and converting order details
            Order order = razorpayClient.orders.fetch(orderId);
            PGOrder pgOrder = razorpayHelper.toPGOrder(razorpayHelper.toRazorpayOrder(order));

            // Fetching and converting payment details
            List<PGPayment> pgPayments = fetchAndMapPayments(razorpayClient, orderId);

            return new PGOrderDetails(pgOrder, pgPayments);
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
    //#endregion


    //#region Get Payments for Order

    /**
     * Fetches all payments for a given order ID.
     */
    @Override
    public List<PGPayment> getPaymentsForOrder(@NotNull Long facilityId, @NotBlank String orderId) {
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
    //#endregion


    //#region Verify Payment Signature

    /**
     * Verifies the payment signature returned by the Checkout to ensure the payment is authentic.
     */
    @Override
    public boolean verifyPaymentSignature(@NotNull Long facilityId, @NotNull @Valid VerifyPaymentSignatureReq req) {
        try {
            // Retrieve the key secret for signature verification
            String keySecret = pgConfigHelper.getRazorpaySecret(facilityId);

            // Build the options object as required by Razorpay SDK
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", req.getPgOrderId());
            options.put("razorpay_payment_id", req.getPgPaymentId());
            options.put("razorpay_signature", req.getPgSignature());

            // Verify using Razorpay SDK utility
            return Utils.verifyPaymentSignature(options, keySecret);

        } catch (RazorpayException e) {
            return false;
        }
    }
    //#endregion


    //#region Capture Payment
    @Override
    public PGPayment capturePayment(@NotNull Long facilityId, @NotNull @Valid PGCapturePaymentReq req) {
        // Trim request strings
        StringTrimmer.trimAllStringsToNull(req);

        // Create Razorpay client
        RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);

        // Capture payment at Razorpay
        JSONObject paymentRequest = new JSONObject();
        paymentRequest.put("amount", razorpayHelper.toPaise(req.getAmount()));
        paymentRequest.put("currency", PGConstants.CURRENCY_INR);

        // Fetch paymentId from request
        Payment payment;
        try {
            payment = razorpayClient.payments.capture(req.getPgPaymentId(), paymentRequest);
        } catch (RazorpayException e) {
            log.error("Razorpay payment capture failed for facilityId: {}, paymentId: {}", facilityId, req.getPgPaymentId(), e);
            PaymentGatewayException ex = new PaymentGatewayException("Failed to capture Razorpay payment");
            ex.setErrorCode(PaymentGatewayException.PG_PAYMENT_CAPTURE_FAILED);
            ex.setTitle("Payment processing error");
            ex.setDetail("Unable to capture payment. Please try again.");
            ex.addDataItem("facilityId", facilityId);
            ex.addDataItem("paymentId", req.getPgPaymentId());
            ex.setSeverity(Severity.CRITICAL);
            ex.setCause(e);
            throw ex;
        }

        // Convert and return the captured payment
        return razorpayHelper.toPGPayment(razorpayHelper.toRazorpayPayment(payment));
    }
    //#endregion


    //#region Get Payment Details
    @Override
    public PGPaymentDetails getPaymentDetails(@NotNull Long facilityId, @NotBlank String paymentId) {
        try {
            RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);

            // Fetch payment
            Payment payment = razorpayClient.payments.fetch(paymentId);
            PGPayment pgPayment = razorpayHelper.toPGPayment(razorpayHelper.toRazorpayPayment(payment));

            // Fetch refunds for payment
            List<Refund> refunds = razorpayClient.payments.fetchAllRefunds(paymentId);
            List<PGRefund> pgRefunds = razorpayHelper.mapRefundsToDomain(refunds);

            return new PGPaymentDetails(pgPayment, pgRefunds);
        } catch (RazorpayException rpe) {
            log.error("Error fetching payment details from Razorpay - facilityId: {}, paymentId: {}", facilityId, paymentId, rpe);
            PaymentGatewayException ex = new PaymentGatewayException("Failed to fetch payment details from Razorpay");
            ex.setSeverity(Severity.CRITICAL);
            ex.addDataItem("facilityId", facilityId);
            ex.addDataItem("paymentId", paymentId);
            ex.setCause(rpe);
            throw ex;
        }
    }
    //#endregion


    //#region Private Helpers
    //#region Get Payments for Order

    /**
     * Fetches payments from Razorpay and converts them to domain models.
     */
    private List<PGPayment> fetchAndMapPayments(RazorpayClient client, String orderId) throws RazorpayException {
        List<PGPayment> pgPayments = new ArrayList<>();
        List<Payment> payments = client.orders.fetchPayments(orderId);
        if (CollectionUtils.isEmpty(payments)) {
            return pgPayments;
        }
        for (Payment payment : payments) {
            pgPayments.add(razorpayHelper.toPGPayment(razorpayHelper.toRazorpayPayment(payment)));
        }
        return pgPayments;
    }
    //#endregion
    //#endregion

}

