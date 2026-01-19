package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.razorpay.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.AppPaymentConfig;
import sentia.aryamba.clinic_mgmt.config.AppPgConfig;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppAmtUtils;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.core.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.*;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGOrderService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgConfigHelper;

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

    private final AppPgConfig appPgConfig;
    private final AppPaymentConfig appPaymentConfig;
    private final AppAmtUtils appAmtUtils;
    private final RazorpayHelper razorpayHelper;
    private final RazorpayDtoHelper razorpayDtoHelper;
    private final PgConfigHelper pgConfigHelper;

    //#region Create Order

    /**
     * Creates a payment order at Razorpay
     * Code Review: COMPLETED
     */
    @SuppressWarnings("ExtractMethodRecommender")
    @Override
    public PGOrder createOrder(@NotNull Long facilityId, @Valid @NotNull CreatePGOrderReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        // Validate Order Amount
        BigDecimal min = appPgConfig.getRazorpayMinSupportedAmount();
        BigDecimal max = appPgConfig.getRazorpayMaxSupportedAmount();
        if (!appAmtUtils.isWithinRange(req.getAmount(), min, max)) {
            var ex = new PaymentGatewayException("Invalid order amount: " + req.getAmount());
            ex.setTitle("Invalid Amount");
            ex.setDetail(String.format("Amount must be between %s and %s", min, max));
            ex.setSeverity(Severity.WARNING);
            throw ex;
        }

        // Create Razorpay Client
        RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);

        try {
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", appAmtUtils.amountMajorToMinor(req.getAmount()));
            orderRequest.put("currency", appPaymentConfig.getCurrency());
            orderRequest.put("receipt", req.getReceiptId());

            if (!CollectionUtils.isEmpty(req.getNotes())) {
                orderRequest.put("notes", new JSONObject(req.getNotes()));
            }

            Order order = razorpayClient.orders.create(orderRequest);
            return razorpayDtoHelper.pgOrderFromRazorpayOrder(razorpayDtoHelper.razorpayOrderFromEntity(order));

        } catch (Exception e) {
            String errorType = (e instanceof RazorpayException) ? "Razorpay" : "Unexpected";
            log.error("{} order creation failed for facilityId: {}", errorType, facilityId, e);

            PaymentGatewayException ex = new PaymentGatewayException("Failed to create Razorpay order");
            ex.setErrorCode(PaymentGatewayException.PG_CREATE_ORDER_FAILED);
            ex.setTitle("Payment processing error");
            ex.setDetail("Unable to create payment order. Please try again.");
            ex.addDataItem("facilityId", facilityId);
            ex.addDataItem("amount", req.getAmount());
            ex.addDataItem("receiptId", req.getReceiptId());
            ex.setSeverity(Severity.CRITICAL);
            ex.setCause(e);
            throw ex;
        }
    }
    //#endregion


    //#region Get Order By ID

    /**
     * Retrieves the details of a specific payment order from Razorpay.
     * Code Review: IN PROGRESS
     */
    @Override
    public PGOrder getOrderById(@NotNull Long facilityId, @NotBlank String orderId) {
        try {
            RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);
            Order order = razorpayClient.orders.fetch(orderId);
            return razorpayDtoHelper.pgOrderFromRazorpayOrder(razorpayDtoHelper.razorpayOrderFromEntity(order));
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
            PGOrder pgOrder = razorpayDtoHelper.pgOrderFromRazorpayOrder(razorpayDtoHelper.razorpayOrderFromEntity(order));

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
     * Verifies the payment signature from Razorpay Checkout to ensure authenticity.
     * Code Review: COMPLETED
     */
    @Override
    public boolean verifyPaymentSignature(@NotNull Long facilityId, @NotBlank String pgOrderId, @NotBlank String pgPaymentId, @NotBlank String pgSignature) {
        try {
            String keySecret = pgConfigHelper.getRazorpaySecret(facilityId);

            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", pgOrderId);
            options.put("razorpay_payment_id", pgPaymentId);
            options.put("razorpay_signature", pgSignature);
            return Utils.verifyPaymentSignature(options, keySecret);

        } catch (RazorpayException e) {
            log.debug("Unable to verify payment signature", e);
            return false;
        }
    }

    /**
     * Verifies the webhook signature from Razorpay to ensure authenticity.
     * Code Review: COMPLETED
     */
    @Override
    public boolean verifyWebhookSignature(@NotNull Long facilityId, @NotBlank String payload, @NotBlank String signature) {
        try {
            String webhookSecret = pgConfigHelper.getRazorpayWebhookSecret(facilityId);
            return Utils.verifyWebhookSignature(payload, signature, webhookSecret);
        } catch (RazorpayException e) {
            log.debug("Webhook signature verification failed", e);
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
        paymentRequest.put("amount", appAmtUtils.amountMajorToMinor(req.getAmount()));
        paymentRequest.put("currency", appPaymentConfig.getCurrency());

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
        return razorpayDtoHelper.pgPaymentFromRazorpayPayment(razorpayDtoHelper.razorpayPaymentFromEntity(payment));
    }
    //#endregion


    //#region Get Payment Details
    @Override
    public PGPaymentDetails getPaymentDetails(@NotNull Long facilityId, @NotBlank String paymentId) {
        try {
            RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);

            // Fetch payment
            Payment payment = razorpayClient.payments.fetch(paymentId);
            PGPayment pgPayment = razorpayDtoHelper.pgPaymentFromRazorpayPayment(razorpayDtoHelper.razorpayPaymentFromEntity(payment));

            // Fetch refunds for payment
            List<Refund> refunds = razorpayClient.payments.fetchAllRefunds(paymentId);
            List<PGRefund> pgRefunds = razorpayDtoHelper.pgRefundListFromRazorpayEntityList(refunds);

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
            pgPayments.add(razorpayDtoHelper.pgPaymentFromRazorpayPayment(razorpayDtoHelper.razorpayPaymentFromEntity(payment)));
        }
        return pgPayments;
    }
    //#endregion
    //#endregion

}

