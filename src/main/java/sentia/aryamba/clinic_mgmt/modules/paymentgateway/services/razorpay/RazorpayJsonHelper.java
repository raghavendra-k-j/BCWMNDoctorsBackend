package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

/**
 * Helper service for safely extracting typed values from Jackson JsonNode objects.
 * <p>
 * Code Review: COMPLETED
 */
@Service
@Validated
public class RazorpayJsonHelper {

    //#region String Helper Methods

    /**
     * Safely extracts a nullable string value from JsonNode.
     * Code Review: COMPLETED
     */
    public String getStringNullable(@NotNull JsonNode node, @NotBlank String key) {
        JsonNode fieldNode = node.get(key);
        if (fieldNode == null || fieldNode.isNull()) {
            return null;
        }
        return fieldNode.asText();
    }

    /**
     * Extracts a required string value from JsonNode.
     * Code Review: COMPLETED
     */
    public String getString(@NotNull JsonNode node, @NotBlank String key, @NotBlank String context) {
        String value = getStringNullable(node, key);
        if (value == null) {
            throw new IllegalStateException(String.format("Required field '%s' is missing in %s", key, context));
        }
        return value;
    }

    /**
     * Extracts a required non-blank string value from JsonNode.
     * Code Review: COMPLETED
     */
    public String getStringNonBlank(@NotNull JsonNode node, @NotBlank String key, @NotBlank String context) {
        String value = getString(node, key, context);
        if (value.isBlank()) {
            throw new IllegalStateException(String.format("Field '%s' cannot be blank in %s", key, context));
        }
        return value;
    }
    //#endregion String Helper Methods


    //#region Integer Helper Methods

    /**
     * Safely extracts a nullable integer value from JsonNode.
     * Code Review: COMPLETED
     */
    public Integer getIntegerNullable(@NotNull JsonNode node, @NotBlank String key) {
        JsonNode fieldNode = node.get(key);
        if (fieldNode == null || fieldNode.isNull() || !fieldNode.isNumber()) {
            return null;
        }
        return fieldNode.asInt();
    }

    /**
     * Extracts a required integer value from JsonNode.
     * Code Review: COMPLETED
     */
    public Integer getInteger(@NotNull JsonNode node, @NotBlank String key, @NotBlank String context) {
        Integer value = getIntegerNullable(node, key);
        if (value == null) {
            throw new IllegalStateException(String.format("Required field '%s' is missing in %s", key, context));
        }
        return value;
    }
    //#endregion Integer Helper Methods


    //#region Boolean Helper Methods

    /**
     * Safely extracts a nullable boolean value from JsonNode.
     * Code Review: COMPLETED
     */
    public Boolean getBooleanNullable(@NotNull JsonNode node, @NotBlank String key) {
        JsonNode fieldNode = node.get(key);
        if (fieldNode == null || fieldNode.isNull() || !fieldNode.isBoolean()) {
            return null;
        }
        return fieldNode.asBoolean();
    }

    /**
     * Extracts a required boolean value from JsonNode.
     * Code Review: COMPLETED
     */
    public Boolean getBoolean(@NotNull JsonNode node, @NotBlank String key, @NotBlank String context) {
        Boolean value = getBooleanNullable(node, key);
        if (value == null) {
            throw new IllegalStateException(String.format("Required field '%s' is missing in %s", key, context));
        }
        return value;
    }
    //#endregion Boolean Helper Methods


    //#region Array Helper Methods

    /**
     * Extracts a string array as List from JsonNode.
     * Returns empty list if the array is missing or null.
     * Code Review: COMPLETED
     */
    public List<String> getStringListOrEmpty(@NotNull JsonNode node, @NotBlank String key) {
        List<String> result = new ArrayList<>();
        JsonNode arrayNode = node.get(key);
        if (arrayNode != null && arrayNode.isArray()) {
            for (JsonNode item : arrayNode) {
                result.add(item.asText());
            }
        }
        return result;
    }
    //#endregion Array Helper Methods


    //#region Nested Node Helper Methods

    /**
     * Navigates to a nested node using path segments.
     * Returns missing node if path does not exist (never null).
     * Code Review: COMPLETED
     */
    public JsonNode getNestedNode(@NotNull JsonNode root, @NotEmpty String... pathSegments) {
        JsonNode current = root;
        for (String segment : pathSegments) {
            current = current.path(segment);
            if (current.isMissingNode()) {
                return current;
            }
        }
        return current;
    }
    //#endregion Nested Node Helper Methods
}
