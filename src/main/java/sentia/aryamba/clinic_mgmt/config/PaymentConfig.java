package sentia.aryamba.clinic_mgmt.config;

import lombok.Getter;
import org.springframework.stereotype.Component;

@Getter
@Component
public class PaymentConfig {
    private static final String CURRENCY = "INR";
    private static final String CURRENCY_SYMBOL = "₹";

    public String getCurrency() {
        return CURRENCY;
    }

    public String getCurrencySymbol() {
        return CURRENCY_SYMBOL;
    }
}
