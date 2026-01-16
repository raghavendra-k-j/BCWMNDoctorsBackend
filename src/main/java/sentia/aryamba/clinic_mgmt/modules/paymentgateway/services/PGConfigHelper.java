package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.constants.PGConfigKeys;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgUiConfig;

/**
 * Service helper for Payment Gateway configurations.
 * Retrieves facility-specific PG settings from ConfigService.
 */
@Service
@RequiredArgsConstructor
public class PGConfigHelper {

    private final ConfigService configService;

    /**
     * Default test credentials (for development/testing only)
     */
    private static final String DEFAULT_RAZORPAY_KEY_ID = "rzp_test_RfxXxtymEhNaIH";
    private static final String DEFAULT_RAZORPAY_KEY_SECRET = "VdRFDOWBJYg9PhgNlDEAlPrz";
    private static final String DEFAULT_RAZORPAY_WEBHOOK_SECRET = "Env@June05";
    private static final String DEFAULT_RAZORPAY_THEME_COLOR = "#3B82F6";

    /**
     * Get payment gateway ui configuration for a facility.
     */
    public PgUiConfig getPgUiConfig(Long facilityId) {
        String pgKey = getRazorpayKey(facilityId);
        String themeColor = getRazorpayThemeColor(facilityId);
        return new PgUiConfig(PGConfigKeys.PG_RAZORPAY_CHECKOUT_URL, pgKey, themeColor);
    }

    /**
     * Get Razorpay Theme Color.
     */
    public String getRazorpayThemeColor(Long facilityId) {
        return configService.getStringValue(facilityId, PGConfigKeys.PG_RAZORPAY_THEME_COLOR, DEFAULT_RAZORPAY_THEME_COLOR);
    }

    /**
     * Get Razorpay Key (Key ID) from ConfigService.
     */
    public String getRazorpayKey(Long facilityId) {
        return configService.getStringValue(facilityId, PGConfigKeys.PG_RAZORPAY_KEY, DEFAULT_RAZORPAY_KEY_ID);
    }

    /**
     * Get Razorpay Secret (Key Secret) from ConfigService.
     */
    public String getRazorpaySecret(Long facilityId) {
        return configService.getStringValue(facilityId, PGConfigKeys.PG_RAZORPAY_SECRET, DEFAULT_RAZORPAY_KEY_SECRET);
    }

    /**
     * Get Razorpay Webhook Secret from ConfigService.
     */
    public String getRazorpayWebhookSecret(Long facilityId) {
        return configService.getStringValue(facilityId, PGConfigKeys.PG_RAZORPAY_WEBHOOK_SECRET, DEFAULT_RAZORPAY_WEBHOOK_SECRET);
    }
}
