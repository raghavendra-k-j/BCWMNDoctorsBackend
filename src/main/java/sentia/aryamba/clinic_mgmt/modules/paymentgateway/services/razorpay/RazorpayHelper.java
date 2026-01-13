package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.razorpay.*;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.exceptions.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.*;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGConfigHelper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Helper for Razorpay operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class RazorpayHelper {

    private final PGConfigHelper pgConfigHelper;

    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    private static final BigDecimal HUNDRED = new BigDecimal("100");


    //#region Client Factory

    /**
     * Creates a new RazorpayClient instance configured with facility-specific keys.
     */
    public RazorpayClient createClient(@NotNull Long facilityId) throws RazorpayException {
        // Retrieving API keys from configuration helper
        String keyId = pgConfigHelper.getRazorpayKey(facilityId);
        String keySecret = pgConfigHelper.getRazorpaySecret(facilityId);
        return new RazorpayClient(keyId, keySecret);
    }

    /**
     * Creates a RazorpayClient, wrapping any checked exceptions into a runtime PaymentGatewayException.
     */
    public RazorpayClient createClientOrThrow(@NotNull Long facilityId) {
        try {
            return createClient(facilityId);
        } catch (RazorpayException e) {
            log.error("Error creating Razorpay client for facilityId {}: {}", facilityId, e.getMessage());
            PaymentGatewayException error = new PaymentGatewayException("Failed to create Razorpay client");
            error.setErrorCode(PaymentGatewayException.PG_CLIENT_INIT_FAILED);
            error.setSeverity(Severity.CRITICAL);
            error.addDataItem("facilityId", facilityId);
            error.setCause(e);
            throw error;
        }
    }
    //#endregion


    //#region Amount Conversion

    /**
     * Converts an amount in Rupees (BigDecimal) to Paise (Long).
     */
    public Integer toPaise(@NotNull BigDecimal amountInRupees) {
        return amountInRupees.multiply(HUNDRED).setScale(0, ROUNDING_MODE).intValue();
    }

    /**
     * Converts an amount in Paise (Integer) to Rupees (BigDecimal).
     */
    public BigDecimal toRupees(Integer amountInPaise) {
        if (amountInPaise == null) {
            return null;
        }
        return BigDecimal.valueOf(amountInPaise).movePointLeft(2);
    }
    //#endregion


    //#region Payment Mapping

    /**
     * Converts a Razorpay SDK Payment object to our RazorpayPayment DTO.
     * Uses manual extraction to ensure only selective fields are mapped.
     */
    public RazorpayPayment toRazorpayPayment(Payment payment) {
        RazorpayPayment dto = new RazorpayPayment();

        // Payment Id and Order Id
        dto.setId(getString(payment, "id"));
        dto.setOrderId(getString(payment, "order_id"));

        // Amount, Status, Method
        dto.setAmount(getInteger(payment, "amount"));
        dto.setStatus(RazorpayPaymentStatus.requireFromValue(getString(payment, "status")));
        dto.setMethod(getString(payment, "method"));

        // Amount Refunded and Refund Status
        dto.setAmountRefunded(getIntegerNullable(payment, "amount_refunded"));
        String refundStatusStr = getStringNullable(payment, "refund_status");
        RazorpayPaymentRefundStatus refundStatus = null;
        if (refundStatusStr != null) {
            refundStatus = RazorpayPaymentRefundStatus.requireFromValue(refundStatusStr);
        }
        dto.setRefundStatus(refundStatus);

        // Fee
        dto.setFee(getIntegerNullable(payment, "fee"));

        return dto;
    }

    /**
     * Converts the intermediate RazorpayPayment DTO to the domain PGPayment model.
     */
    public PGPayment toPGPayment(RazorpayPayment rzpPayment) {
        return PGPayment.builder()
                .pgPaymentRefId(rzpPayment.getId())
                .pgOrderId(rzpPayment.getOrderId())
                .amount(toRupees(rzpPayment.getAmount()))
                .status(mapToPGPaymentStatus(rzpPayment.getStatus()))
                .method(rzpPayment.getMethod())
                .amountRefunded(toRupees(rzpPayment.getAmountRefunded()))
                .refundStatus(mapToPGRefundStatus(rzpPayment.getRefundStatus()))
                .fee(toRupees(rzpPayment.getFee())).build();
    }
    //#endregion


    //#region Status Mapping

    /**
     * Maps Razorpay payment status to domain PGPaymentStatus.
     */
    private PGPaymentStatus mapToPGPaymentStatus(@NotNull RazorpayPaymentStatus status) {
        return switch (status) {
            case CREATED -> PGPaymentStatus.PENDING;
            case AUTHORIZED -> PGPaymentStatus.AUTHORIZED;
            case CAPTURED -> PGPaymentStatus.CAPTURED;
            case REFUNDED -> PGPaymentStatus.REFUNDED;
            case FAILED -> PGPaymentStatus.FAILED;
        };
    }

    /**
     * Maps Razorpay refund status to domain PGPaymentRefundStatus.
     */
    private PGPaymentRefundStatus mapToPGRefundStatus(RazorpayPaymentRefundStatus status) {
        if (status == null) {
            return PGPaymentRefundStatus.NONE;
        }
        return switch (status) {
            case PARTIAL -> PGPaymentRefundStatus.PARTIAL;
            case FULL -> PGPaymentRefundStatus.FULL;
        };
    }

    /**
     * Extracts and maps Razorpay order status from the Order object.
     */
    private RazorpayOrderStatus getRazorpayOrderStatus(Order order, String key) {
        String statusStr = getString(order, key);
        return switch (statusStr.toLowerCase()) {
            case "created" -> RazorpayOrderStatus.CREATED;
            case "attempted" -> RazorpayOrderStatus.ATTEMPTED;
            case "paid" -> RazorpayOrderStatus.PAID;
            default -> throw new IllegalArgumentException("Unknown or unsupported Razorpay order status: " + statusStr);
        };
    }

    /**
     * Maps Razorpay order status to domain PGOrderStatus.
     */
    private PGOrderStatus mapToPGOrderStatus(@NotNull RazorpayOrderStatus status) {
        return switch (status) {
            case CREATED, ATTEMPTED -> PGOrderStatus.PENDING;
            case PAID -> PGOrderStatus.PAID;
        };
    }

    /**
     * Maps Razorpay refund status to domain PGRefundStatus (for refund entity).
     */
    private PGRefundStatus mapToRefundStatus(RazorpayRefundStatus status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case PENDING -> PGRefundStatus.PENDING;
            case PROCESSED -> PGRefundStatus.PROCESSED;
            case FAILED -> PGRefundStatus.FAILED;
        };
    }
    //#endregion


    //#region Order Mapping

    /**
     * Maps a raw Razorpay SDK Order object to our internal RazorpayOrder DTO.
     */
    public RazorpayOrder toRazorpayOrder(Order order) {
        RazorpayOrder rzpOrder = new RazorpayOrder();
        rzpOrder.setId(getString(order, "id"));
        rzpOrder.setAmount(getInteger(order, "amount"));
        rzpOrder.setAmountPaid(getIntegerNullable(order, "amount_paid"));
        rzpOrder.setAmountDue(getIntegerNullable(order, "amount_due"));
        rzpOrder.setReceipt(getStringNullable(order, "receipt"));
        rzpOrder.setStatus(getRazorpayOrderStatus(order, "status"));
        rzpOrder.setAttempts(getInteger(order, "attempts"));
        rzpOrder.setNotes(getStringMap(order, "notes"));
        return rzpOrder;
    }

    /**
     * Converts a RazorpayOrder DTO to the generic domain PGOrder model.
     */
    public PGOrder toPGOrder(RazorpayOrder rzpOrder) {
        return PGOrder.builder()
                .pgOrderId(rzpOrder.getId())
                .receiptId(rzpOrder.getReceipt())
                .status(mapToPGOrderStatus(rzpOrder.getStatus()))
                .amount(toRupees(rzpOrder.getAmount()))
                .amountPaid(toRupees(rzpOrder.getAmountPaid()))
                .amountDue(toRupees(rzpOrder.getAmountDue()))
                .build();
    }
    //#endregion


    //#region Private Data Extraction Helpers
    //#region String Extraction

    /**
     * Extracts string or throws if missing.
     */
    private String getString(com.razorpay.Entity entity, String key) {
        String value = getStringNullable(entity, key);
        if (value == null) {
            throw new IllegalArgumentException("Missing required field: " + key);
        }
        return value;
    }

    /**
     * Extracts string or returns null if missing.
     */
    private String getStringNullable(com.razorpay.Entity entity, String key) {
        Object value = entity.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        return value.toString();
    }
    //#endregion

    //#region Integer Extraction

    /**
     * Extracts Integer or throws if missing.
     */
    private Integer getInteger(com.razorpay.Entity entity, String key) {
        Integer value = getIntegerNullable(entity, key);
        if (value == null) {
            throw new IllegalArgumentException("Missing required field: " + key);
        }
        return value;
    }

    /**
     * Extracts Integer or returns null if missing.
     */
    private Integer getIntegerNullable(com.razorpay.Entity entity, String key) {
        Object value = entity.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    //#endregion

    //#region Map Extraction

    /**
     * Extracts a map of strings from a JSONObject field.
     */
    private Map<String, String> getStringMap(com.razorpay.Entity entity, String key) {
        Object value = entity.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        if (value instanceof JSONObject jsonObject) {
            Map<String, String> map = new HashMap<>();
            Iterator<String> keys = jsonObject.keys();
            while (keys.hasNext()) {
                String mapKey = keys.next();
                Object mapValue = jsonObject.get(mapKey);
                if (mapValue != null && !JSONObject.NULL.equals(mapValue)) {
                    map.put(mapKey, mapValue.toString());
                }
            }
            return map;
        }
        return null;
    }
    //#endregion
    //#endregion


    //#region Refund Mapping

    /**
     * Converts a Razorpay SDK Refund object to our RazorpayRefund DTO.
     */
    public RazorpayRefund toRazorpayRefund(Refund refund) {
        RazorpayRefund dto = new RazorpayRefund();
        dto.setId(getString(refund, "id"));
        dto.setAmount(getInteger(refund, "amount"));
        dto.setPaymentId(getString(refund, "payment_id"));
        String statusStr = getStringNullable(refund, "status");
        dto.setStatus(RazorpayRefundStatus.requireFromValue(statusStr));
        return dto;
    }

    /**
     * Converts the intermediate RazorpayRefund DTO to the domain PGRefund model.
     */
    public PGRefund toPGRefund(RazorpayRefund rzpRefund) {
        return PGRefund.builder()
                .pgRefundId(rzpRefund.getId())
                .pgPaymentId(rzpRefund.getPaymentId())
                .amount(toRupees(rzpRefund.getAmount()))
                .status(mapToRefundStatus(rzpRefund.getStatus()))
                .build();
    }

    /**
     * Maps a list of Razorpay SDK Refund objects to domain PGRefund models.
     */
    public List<PGRefund> mapRefundsToDomain(List<Refund> refunds) {
        List<PGRefund> pgRefunds = new ArrayList<>();
        if (refunds == null || refunds.isEmpty()) {
            return pgRefunds;
        }
        for (Refund refund : refunds) {
            pgRefunds.add(toPGRefund(toRazorpayRefund(refund)));
        }
        return pgRefunds;
    }
    //#endregion


    //#region Webhook Signature Verification

    /**
     * Verifies Razorpay webhook signature using HMAC-SHA256.
     */
    public boolean verifyWebhookSignature(String payload, String signature, String webhookSecret) {
        try {
            String generatedSignature = generateHmacSha256(payload, webhookSecret);
            return generatedSignature.equals(signature);
        } catch (Exception e) {
            log.error("Webhook signature verification failed", e);
            return false;
        }
    }

    /**
     * Generates HMAC-SHA256 signature for the given payload.
     */
    private String generateHmacSha256(String payload, String secret) throws Exception {
        javax.crypto.Mac sha256Hmac = javax.crypto.Mac.getInstance("HmacSHA256");
        javax.crypto.spec.SecretKeySpec secretKey = new javax.crypto.spec.SecretKeySpec(
                secret.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256"
        );
        sha256Hmac.init(secretKey);
        byte[] hash = sha256Hmac.doFinal(payload.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return bytesToHex(hash);
    }

    /**
     * Converts byte array to hex string.
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
    //#endregion
}
