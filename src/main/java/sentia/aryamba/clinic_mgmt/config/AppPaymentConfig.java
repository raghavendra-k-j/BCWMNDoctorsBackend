package sentia.aryamba.clinic_mgmt.config;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Application Level Payment Configurations
 * Note: Supports only INR currency and Indian transactions.
 * Follows Indian tax rounding rules: nearest rupee (50p+ rounds up)
 * Code Review: COMPLETED
 */
@Getter
@Component
public class AppPaymentConfig {
    private static final String CURRENCY = "INR";
    private static final String CURRENCY_SYMBOL = "₹";
    private static final int DECIMAL_PLACES = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public String getCurrency() {
        return CURRENCY;
    }

    public String getCurrencySymbol() {
        return CURRENCY_SYMBOL;
    }

    public int getDecimalPlaces() {
        return DECIMAL_PLACES;
    }

    public RoundingMode getRoundingMode() {
        return ROUNDING_MODE;
    }

    public BigDecimal getHundred() {
        return HUNDRED;
    }

}
