package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.exceptions.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGOrder;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGOrderStatus;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGPayment;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGPaymentRefundStatus;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGRefund;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGRefundStatus;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGConfigHelper;

/**
 * Consolidated helper for Razorpay operations.
 * Handles client creation, amount conversion, and order mapping.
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
            error.setErrorCode(PaymentGatewayException.PG_INIT_FAILED);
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
    public Long toPaise(@NotNull BigDecimal amountInRupees) {
        return amountInRupees.multiply(HUNDRED)
                .setScale(0, ROUNDING_MODE)
                .longValue();
    }

    /**
     * Converts an amount in Paise (Integer) to Rupees (BigDecimal).
     */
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

    //#region Order Mapping

    /**
     * Maps a raw Razorpay SDK Order object to our internal RazorpayOrder DTO.
     */
    public RazorpayOrder toRazorpayOrder(Order order) {
        RazorpayOrder rzpOrder = new RazorpayOrder();
        rzpOrder.setId(getString(order, "id"));
        rzpOrder.setEntity(getString(order, "entity"));
        rzpOrder.setAmount(getInteger(order, "amount"));
        rzpOrder.setAmountPaid(getIntegerNullable(order, "amount_paid"));
        rzpOrder.setAmountDue(getIntegerNullable(order, "amount_due"));
        rzpOrder.setCurrency(getString(order, "currency"));
        rzpOrder.setReceipt(getStringNullable(order, "receipt"));
        rzpOrder.setOfferId(getStringNullable(order, "offer_id"));
        rzpOrder.setOffers(getStringList(order, "offers"));
        rzpOrder.setStatus(getRazorpayOrderStatus(order, "status"));
        rzpOrder.setAttempts(getInteger(order, "attempts"));
        rzpOrder.setNotes(getStringMap(order, "notes"));
        rzpOrder.setCreatedAt(getDateNullable(order, "created_at"));
        return rzpOrder;
    }

    /**
     * Converts a RazorpayOrder DTO to the generic domain PGOrder model.
     */
    public PGOrder toPGOrder(RazorpayOrder rzpOrder) {
        return PGOrder.builder()
                .pgRefId(rzpOrder.getId())
                .receiptId(rzpOrder.getReceipt())
                .status(mapToPGOrderStatus(rzpOrder.getStatus()))
                .amount(toRupees(rzpOrder.getAmount()))
                .amountPaid(toRupees(rzpOrder.getAmountPaid()))
                .amountDue(toRupees(rzpOrder.getAmountDue()))
                .createdAt(toLocalDateTime(rzpOrder.getCreatedAt()))
                .build();
    }

    /**
     * Convenience method to convert a raw Razorpay SDK Order directly to a domain PGOrder.
     */
    public PGOrder toPGOrder(Order order) {
        return toPGOrder(toRazorpayOrder(order));
    }

    /**
     * Maps the Razorpay-specific order status to the generic PGOrderStatus.
     */
    private PGOrderStatus mapToPGOrderStatus(@NotNull RazorpayOrderStatus status) {
        return switch (status) {
            case CREATED, ATTEMPTED -> PGOrderStatus.PENDING;
            case PAID -> PGOrderStatus.PAID;
        };
    }

    /**
     * Converts a java.util.Date object to a LocalDateTime object.
     */
    private LocalDateTime toLocalDateTime(java.util.Date date) {
        if (date == null) {
            return null;
        }
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    //#endregion

    //#region Private Data Extraction Helpers

    /**
     * Safely extracts a required String value from a Razorpay Entity object.
     */
    private String getString(com.razorpay.Entity entity, String key) {
        String value = getStringNullable(entity, key);
        if (value == null) {
            throw new IllegalArgumentException("Missing required field: " + key);
        }
        return value;
    }

    /**
     * Safely extracts an optional String value from a Razorpay Entity object.
     */
    private String getStringNullable(com.razorpay.Entity entity, String key) {
        Object value = entity.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        return value.toString();
    }

    /**
     * Safely extracts a required Integer value from a Razorpay Entity object.
     */
    private Integer getInteger(com.razorpay.Entity entity, String key) {
        Integer value = getIntegerNullable(entity, key);
        if (value == null) {
            throw new IllegalArgumentException("Missing required field: " + key);
        }
        return value;
    }

    /**
     * Safely extracts an optional Integer value from a Razorpay Entity object.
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
            log.warn("Failed to parse integer for key '{}': {}", key, value);
            return null;
        }
    }

    /**
     * Safely extracts an optional Date value from a Razorpay Entity object.
     */
    private Date getDateNullable(com.razorpay.Entity entity, String key) {
        Object value = entity.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        if (value instanceof Date) {
            return (Date) value;
        }
        log.warn("Value for key '{}' is not a Date object: {}", key, value);
        return null;
    }

    /**
     * Safely extracts a list of strings from a Razorpay Entity object.
     */
    private List<String> getStringList(com.razorpay.Entity entity, String key) {
        Object value = entity.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        if (value instanceof JSONArray jsonArray) {
            List<String> list = new ArrayList<>();
            for (int i = 0; i < jsonArray.length(); i++) {
                Object item = jsonArray.get(i);
                if (item != null && !JSONObject.NULL.equals(item)) {
                    list.add(item.toString());
                }
            }
            return list;
        }
        return null;
    }

    /**
     * Safely extracts a map of strings from a Razorpay Entity object.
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

    /**
     * Safely extracts and converts the order status string to a RazorpayOrderStatus enum.
     */
    private RazorpayOrderStatus getRazorpayOrderStatus(Order order, String key) {
        String statusStr = getString(order, key);
        return switch (statusStr.toLowerCase()) {
            case "created" -> RazorpayOrderStatus.CREATED;
            case "attempted" -> RazorpayOrderStatus.ATTEMPTED;
            case "paid" -> RazorpayOrderStatus.PAID;
            default -> {
                log.error("Unknown Razorpay order status encountered: {}", statusStr);
                throw new IllegalArgumentException("Unknown or unsupported Razorpay order status: " + statusStr);
            }
        };
    }

    //#endregion

    //#region Payment Mapping

    /**
     * Converts a Razorpay SDK Payment object to our RazorpayPayment DTO.
     * Uses manual extraction to ensure only selective fields are mapped.
     */
    public RazorpayPayment toRazorpayPayment(com.razorpay.Payment payment) {
        RazorpayPayment dto = new RazorpayPayment();
        dto.setId(getStringNullable(payment, "id"));
        dto.setAmount(getIntegerNullable(payment, "amount"));
        
        // Status Enum Mapping
        String statusStr = getStringNullable(payment, "status");
        if (statusStr != null) {
            try {
                dto.setStatus(RazorpayPaymentStatus.valueOf(statusStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Unknown payment status: {}", statusStr);
            }
        }
        
        dto.setMethod(getStringNullable(payment, "method"));
        dto.setAmountRefunded(getIntegerNullable(payment, "amount_refunded"));
        
        // Refund Status Enum Mapping
        String refundStatusStr = getStringNullable(payment, "refund_status");
        if (refundStatusStr != null && !refundStatusStr.isEmpty()) {
            try {
                dto.setRefundStatus(RazorpayPaymentRefundStatus.valueOf(refundStatusStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Unknown refund status: {}", refundStatusStr);
            }
        }

        // Captured boolean
        Object capturedVal = payment.get("captured");
        if (capturedVal instanceof Boolean) {
            dto.setCaptured((Boolean) capturedVal);
        }

        dto.setFee(getIntegerNullable(payment, "fee"));
        
        // Error fields
        dto.setErrorCode(getStringNullable(payment, "error_code"));
        dto.setErrorDescription(getStringNullable(payment, "error_description"));
        dto.setErrorSource(getStringNullable(payment, "error_source"));
        dto.setErrorStep(getStringNullable(payment, "error_step"));
        dto.setErrorReason(getStringNullable(payment, "error_reason"));
        
        dto.setCreatedAt(getDateNullable(payment, "created_at"));
        
        return dto;
    }

    /**
     * Converts the intermediate RazorpayPayment DTO to the domain PGPayment model.
     */
    public PGPayment toPGPayment(RazorpayPayment rzpPayment, String orderId) {
        return PGPayment.builder()
                .pgPaymentRefId(rzpPayment.getId())
                .orderId(orderId)
                .amount(toRupees(rzpPayment.getAmount()))
                .status(mapToPGPaymentStatus(rzpPayment.getStatus()))
                .method(rzpPayment.getMethod())
                .refundStatus(mapToPGRefundStatus(rzpPayment.getRefundStatus()))
                .fee(toRupees(rzpPayment.getFee()))
                .createdAt(toLocalDateTime(rzpPayment.getCreatedAt()))
                .build();
    }

    /**
     * Maps Razorpay payment status to domain PGPaymentStatus.
     */
    private PGPaymentStatus mapToPGPaymentStatus(RazorpayPaymentStatus status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case CREATED -> PGPaymentStatus.CREATED;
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
    
    //#endregion

    //#region Refund Mapping

    /**
     * Converts a Razorpay SDK Refund object to our RazorpayRefund DTO.
     */
    public RazorpayRefund toRazorpayRefund(com.razorpay.Refund refund) {
        RazorpayRefund dto = new RazorpayRefund();
        dto.setId(getStringNullable(refund, "id"));
        dto.setAmount(getIntegerNullable(refund, "amount"));
        dto.setPaymentId(getStringNullable(refund, "payment_id"));
        
        String statusStr = getStringNullable(refund, "status");
        if (statusStr != null) {
            try {
                dto.setStatus(RazorpayRefundStatus.valueOf(statusStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Unknown refund status: {}", statusStr);
            }
        }
        
        dto.setCreatedAt(getDateNullable(refund, "created_at"));
        return dto;
    }

    /**
     * Converts the intermediate RazorpayRefund DTO to the domain PGRefund model.
     */
    public PGRefund toPGRefund(RazorpayRefund rzpRefund) {
        return PGRefund.builder()
                .pgRefundRefId(rzpRefund.getId())
                .pgPaymentRefId(rzpRefund.getPaymentId())
                .amount(toRupees(rzpRefund.getAmount()))
                .status(mapToRefundStatus(rzpRefund.getStatus()))
                .createdAt(toLocalDateTime(rzpRefund.getCreatedAt()))
                .build();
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
}
