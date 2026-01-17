package sentia.aryamba.clinic_mgmt.modules.commons.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.PaymentConfig;

import java.math.BigDecimal;

/**
 * Application level amount utility service
 */
@Service
@RequiredArgsConstructor
public class AppAmtUtils {

    private final PaymentConfig paymentConfig;

    /**
     * Formats the amount for display.
     * If the amount has no fractional part, it is returned as an integer string.
     * Otherwise, it is returned with two decimal places.
     * Example: 100.00 -> "100", 99.50 -> "99.50"
     */
    public String fmtAmount(@NotNull BigDecimal amount) {
        if (amount.scale() <= 0 || amount.stripTrailingZeros().scale() <= 0) {
            return String.valueOf(amount.longValue());
        } else {
            return String.format("%.2f", amount);
        }
    }

    /**
     * Formats the amount with the Indian Rupee symbol for display.
     * Example: 100.00 -> "₹100", 99.50 -> "₹99.50"
     */
    public String fmtAmountWithSymbol(@NotNull BigDecimal amount) {
        return paymentConfig.getCurrencySymbol() + fmtAmount(amount);
    }

}
