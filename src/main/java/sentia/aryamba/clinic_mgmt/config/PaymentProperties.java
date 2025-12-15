package sentia.aryamba.clinic_mgmt.config;

import java.math.BigDecimal;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Application-level payment configuration properties.
 * 
 * Configure in application.properties:
 * <pre>
 * appointments.payments.min-pg-amount=1
 * appointments.payments.max-pg-amount=100000
 * </pre>
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "appointments.payments")
public class PaymentProperties {

    /**
     * Minimum amount (in INR) required for payment gateway order.
     * Amounts below this (but > 0) will be rejected.
     * Default: 1 (₹1)
     */
    private BigDecimal minPgAmount = BigDecimal.ONE;

    /**
     * Maximum amount (in INR) allowed for payment gateway order.
     * Amounts above this will be rejected.
     * Default: 100000 (₹1,00,000)
     */
    private BigDecimal maxPgAmount = new BigDecimal("100000");

    /**
     * Check if the given amount is exactly zero (free appointment).
     */
    public boolean isFreeAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) == 0;
    }

    /**
     * Check if the given amount is valid for payment gateway.
     * @return true if amount >= minPgAmount AND amount <= maxPgAmount
     */
    public boolean isValidPaidAmount(BigDecimal amount) {
        if (amount == null) return false;
        return amount.compareTo(minPgAmount) >= 0 && amount.compareTo(maxPgAmount) <= 0;
    }

    /**
     * Validate the payment amount for appointment creation.
     * @param amount The fee amount
     * @return null if valid, error message if invalid
     */
    public String validateAmount(BigDecimal amount) {
        if (amount == null) {
            return "Payment amount is required";
        }
        
        // Zero is always valid (free appointment)
        if (isFreeAmount(amount)) {
            return null;
        }
        
        // Negative amounts are invalid
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            return "Payment amount cannot be negative";
        }
        
        // Check minimum
        if (amount.compareTo(minPgAmount) < 0) {
            return String.format("Payment amount must be at least ₹%s or exactly ₹0 for free appointments", 
                    minPgAmount.stripTrailingZeros().toPlainString());
        }
        
        // Check maximum
        if (amount.compareTo(maxPgAmount) > 0) {
            return String.format("Payment amount cannot exceed ₹%s", 
                    maxPgAmount.stripTrailingZeros().toPlainString());
        }
        
        return null; // Valid
    }
}
