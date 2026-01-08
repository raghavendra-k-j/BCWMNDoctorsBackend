package sentia.aryamba.clinic_mgmt.config;

import org.springframework.stereotype.Component;

/**
 * Razorpay configuration - provides static checkout URL.
 */
@Component
public class RazorpayConfig {

    public static final String CHECKOUT_BASE_URL = "https://checkout.razorpay.com";

    public String getCheckoutBaseUrl() {
        return CHECKOUT_BASE_URL;
    }
}
