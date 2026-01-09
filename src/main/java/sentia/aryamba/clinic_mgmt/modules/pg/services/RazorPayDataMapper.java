package sentia.aryamba.clinic_mgmt.modules.pg.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.razorpay.Order;

import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.pg.models.PGOrderDetails;
import sentia.aryamba.clinic_mgmt.modules.pg.models.RazorpayOrder;
import sentia.aryamba.clinic_mgmt.modules.pg.models.RazorpayOrderStatus;

@Service
@RequiredArgsConstructor
public class RazorPayDataMapper {

    private final RzpAmtUtil rzpAmtUtil;

    /**
     * Converts the Raw Razorpay Order to Type Safe RazorpayOrder Data Model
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
        rzpOrder.setStatus(getOrderStatus(order, "status"));
        rzpOrder.setAttempts(getInteger(order, "attempts"));
        rzpOrder.setNotes(getStringMap(order, "notes"));
        rzpOrder.setCreatedAt(getInteger(order, "created_at"));
        return rzpOrder;
    }

    /**
     * Converts the RazorpayOrder to PGOrderDetails
     */
    public PGOrderDetails toPgOrderDetails(RazorpayOrder rzpOrder) {
        return PGOrderDetails.builder()
                .pgRefId(rzpOrder.getId())
                .receiptId(rzpOrder.getReceipt())
                .status(rzpOrder.getStatus().name())
                .amount(rzpAmtUtil.toBigDecimal(rzpOrder.getAmount()))
                .amountPaid(rzpAmtUtil.toBigDecimal(rzpOrder.getAmountPaid()))
                .amountDue(rzpAmtUtil.toBigDecimal(rzpOrder.getAmountDue()))
                .build();
    }

    //#region Private Helpers



    /**
     * Safely extracts a String value from the Razorpay Order object.
     * Throws exception if null.
     */
    private String getString(Order order, String key) {
        String value = getStringNullable(order, key);
        if (value == null) {
            throw new IllegalArgumentException("Missing required field: " + key);
        }
        return value;
    }

    /**
     * Safely extracts a String value from the Razorpay Order object.
     * Returns null if missing.
     */
    private String getStringNullable(Order order, String key) {
        Object value = order.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        return value.toString();
    }

    /**
     * Safely extracts an Integer value from the Razorpay Order object.
     * Throws exception if null.
     */
    private Integer getInteger(Order order, String key) {
        Integer value = getIntegerNullable(order, key);
        if (value == null) {
            throw new IllegalArgumentException("Missing required field: " + key);
        }
        return value;
    }

    /**
     * Safely extracts an Integer value from the Razorpay Order object.
     * Returns null if missing.
     */
    private Integer getIntegerNullable(Order order, String key) {
        Object value = order.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Integer.parseInt(value.toString());
    }


    /**
     * Safely extracts a List of Strings from the Razorpay Order object.
     */
    private List<String> getStringList(Order order, String key) {
        Object value = order.get(key);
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
     * Safely extracts a Map of Strings from the Razorpay Order object.
     */
    private Map<String, String> getStringMap(Order order, String key) {
        Object value = order.get(key);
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
     * Safely extracts and converts order status string to RazorpayOrderStatus enum.
     */
    private RazorpayOrderStatus getOrderStatus(Order order, String key) {
        String statusStr = getString(order, key);
        return switch (statusStr.toLowerCase()) {
            case "created" -> RazorpayOrderStatus.CREATED;
            case "attempted" -> RazorpayOrderStatus.ATTEMPTED;
            case "paid" -> RazorpayOrderStatus.PAID;
            default -> throw new IllegalArgumentException("Unknown status: " + statusStr);
        };
    }
    //#endregion

}
