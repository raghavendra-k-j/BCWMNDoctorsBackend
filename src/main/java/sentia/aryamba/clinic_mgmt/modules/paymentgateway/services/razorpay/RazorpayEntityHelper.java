package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.razorpay.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Helper service for safely extracting typed values from Razorpay SDK Entity objects.
 * Code Review: COMPLETED
 */
@Service
@Validated
public class RazorpayEntityHelper {

    //#region String Helper Methods

    /**
     * Safely extracts a nullable string value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public String getStringNullable(@NotNull Entity rzpEntity, @NotBlank String key) {
        Object value = rzpEntity.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        return value.toString();
    }

    /**
     * Extracts a required string value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public String getString(@NotNull Entity rzpEntity, @NotBlank String key) {
        String value = getStringNullable(rzpEntity, key);
        if (value == null) {
            throw new IllegalArgumentException("Razorpay entity missing required string key: " + key);
        }
        return value;
    }

    /**
     * Extracts a required non-blank string value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public String getStringNonBlank(@NotNull Entity rzpEntity, @NotBlank String key) {
        String value = getString(rzpEntity, key);
        if (value.isBlank()) {
            throw new IllegalArgumentException("Razorpay entity key cannot be blank: " + key);
        }
        return value;
    }
    //#endregion String Helper Methods

    //#region Integer Helper Methods

    /**
     * Safely extracts a nullable integer value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public Integer getIntegerNullable(@NotNull Entity rzpEntity, @NotBlank String key) {
        Object value = rzpEntity.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        if (value instanceof Integer intValue) {
            return intValue;
        }
        if (value instanceof Number numValue) {
            return numValue.intValue();
        }
        throw new IllegalArgumentException("Razorpay entity key is not an integer: " + key);
    }

    /**
     * Extracts a required integer value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public Integer getInteger(@NotNull Entity rzpEntity, @NotBlank String key) {
        Integer value = getIntegerNullable(rzpEntity, key);
        if (value == null) {
            throw new IllegalArgumentException("Razorpay entity missing required integer key: " + key);
        }
        return value;
    }
    //#endregion Integer Helper Methods

    //#region Long Helper Methods

    /**
     * Safely extracts a nullable long value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public Long getLongNullable(@NotNull Entity rzpEntity, @NotBlank String key) {
        Object value = rzpEntity.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        if (value instanceof Long longValue) {
            return longValue;
        }
        if (value instanceof Number numValue) {
            return numValue.longValue();
        }
        if (value instanceof String strValue) {
            try {
                return Long.parseLong(strValue);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Razorpay entity key cannot be converted to Long: " + key, e);
            }
        }
        if (value instanceof java.util.Date dateValue) {
            // Razorpay SDK may return timestamps as Date objects
            // getTime() returns milliseconds, convert to seconds for Unix timestamp
            return dateValue.getTime() / 1000;
        }
        throw new IllegalArgumentException("Razorpay entity key is not a long: " + key + " (actual type: " + value.getClass().getSimpleName() + ")");
    }

    /**
     * Extracts a required long value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public Long getLong(@NotNull Entity rzpEntity, @NotBlank String key) {
        Long value = getLongNullable(rzpEntity, key);
        if (value == null) {
            throw new IllegalArgumentException("Razorpay entity missing required long key: " + key);
        }
        return value;
    }
    //#endregion Long Helper Methods

    //#region Boolean Helper Methods

    /**
     * Safely extracts a nullable boolean value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public Boolean getBooleanNullable(@NotNull Entity rzpEntity, @NotBlank String key) {
        Object value = rzpEntity.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        if (value instanceof Boolean boolValue) {
            return boolValue;
        }
        throw new IllegalArgumentException("Razorpay entity key is not a boolean: " + key);
    }

    /**
     * Extracts a required boolean value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public Boolean getBoolean(@NotNull Entity rzpEntity, @NotBlank String key) {
        Boolean value = getBooleanNullable(rzpEntity, key);
        if (value == null) {
            throw new IllegalArgumentException("Razorpay entity missing required boolean key: " + key);
        }
        return value;
    }
    //#endregion Boolean Helper Methods

    //#region BigDecimal Helper Methods

    /**
     * Safely extracts a nullable BigDecimal value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public BigDecimal getBigDecimalNullable(@NotNull Entity rzpEntity, @NotBlank String key) {
        Object value = rzpEntity.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        if (value instanceof BigDecimal decimalValue) {
            return decimalValue;
        }
        if (value instanceof Number numValue) {
            return new BigDecimal(numValue.toString());
        }
        if (value instanceof String strValue) {
            try {
                return new BigDecimal(strValue);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Razorpay entity key cannot be converted to BigDecimal: " + key, e);
            }
        }
        throw new IllegalArgumentException("Razorpay entity key is not a valid number: " + key);
    }

    /**
     * Extracts a required BigDecimal value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public BigDecimal getBigDecimal(@NotNull Entity rzpEntity, @NotBlank String key) {
        BigDecimal value = getBigDecimalNullable(rzpEntity, key);
        if (value == null) {
            throw new IllegalArgumentException("Razorpay entity missing required BigDecimal key: " + key);
        }
        return value;
    }
    //#endregion BigDecimal Helper Methods

    //#region JSONObject Helper Methods

    /**
     * Safely extracts a nullable JSONObject value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public JSONObject getJSONObjectNullable(@NotNull Entity rzpEntity, @NotBlank String key) {
        Object value = rzpEntity.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        if (value instanceof JSONObject jsonValue) {
            return jsonValue;
        }
        throw new IllegalArgumentException("Razorpay entity key is not a JSONObject: " + key);
    }

    /**
     * Extracts a required JSONObject value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public JSONObject getJSONObject(@NotNull Entity rzpEntity, @NotBlank String key) {
        JSONObject value = getJSONObjectNullable(rzpEntity, key);
        if (value == null) {
            throw new IllegalArgumentException("Razorpay entity missing required JSONObject key: " + key);
        }
        return value;
    }
    //#endregion JSONObject Helper Methods

    //#region Map Helper Methods

    /**
     * Safely extracts a nullable Map value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public Map<String, Object> getMapNullable(@NotNull Entity rzpEntity, @NotBlank String key) {
        Object value = rzpEntity.get(key);
        if (value == null || JSONObject.NULL.equals(value)) {
            return null;
        }
        if (value instanceof JSONObject jsonValue) {
            return jsonValue.toMap();
        }
        throw new IllegalArgumentException("Razorpay entity key is not a JSONObject and cannot be converted to Map: " + key);
    }

    /**
     * Extracts a required Map value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public Map<String, Object> getMap(@NotNull Entity rzpEntity, @NotBlank String key) {
        Map<String, Object> value = getMapNullable(rzpEntity, key);
        if (value == null) {
            throw new IllegalArgumentException("Razorpay entity missing required Map key: " + key);
        }
        return value;
    }
    //#endregion Map Helper Methods

    //#region String Map Helper Methods

    /**
     * Safely extracts a nullable Map<String, String> value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public Map<String, String> getStringMapNullable(@NotNull Entity rzpEntity, @NotBlank String key) {
        JSONObject jsonObject = getJSONObjectNullable(rzpEntity, key);
        if (jsonObject == null) {
            return null;
        }

        Map<String, Object> rawMap = jsonObject.toMap();
        Map<String, String> stringMap = new HashMap<>();

        for (Map.Entry<String, Object> entry : rawMap.entrySet()) {
            Object value = entry.getValue();
            if (value == null || JSONObject.NULL.equals(value)) {
                stringMap.put(entry.getKey(), null);
            } else {
                stringMap.put(entry.getKey(), value.toString());
            }
        }

        return stringMap;
    }

    /**
     * Extracts a required Map<String, String> value from Razorpay entity.
     * Code Review: COMPLETED
     */
    public Map<String, String> getStringMap(@NotNull Entity rzpEntity, @NotBlank String key) {
        Map<String, String> value = getStringMapNullable(rzpEntity, key);
        if (value == null) {
            throw new IllegalArgumentException("Razorpay entity missing required Map key: " + key);
        }
        return value;
    }
    //#endregion String Map Helper Methods

}
