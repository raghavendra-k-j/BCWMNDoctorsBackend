package sentia.aryamba.clinic_mgmt.modules.pg.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.RazorpayConfig;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.exceptions.ConfigurationException;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.pg.constants.PGKeys;
import sentia.aryamba.clinic_mgmt.modules.pg.models.PaymentConfig;

/**
 * Service helper for Payment Gateway configurations.
 */
@Service
@RequiredArgsConstructor
public class PGConfigHelper {

    private final ConfigService configService;

    /**
     * For Testing Purpose, Added Default Credentials
     */
    private static final String DEFAULT_KEY_ID = "rzp_test_RfxXxtymEhNaIH";
    private static final String DEFAULT_KEY_SECRET = "VdRFDOWBJYg9PhgNlDEAlPrz";

    /**
     * Get payment gateway configuration for a facility
     */
    public PaymentConfig getPaymentConfig(Long facilityId) {
        String pgKey = getPgKey(facilityId);
        String themeColor = getThemeColor(facilityId);

        return new PaymentConfig(RazorpayConfig.CHECKOUT_BASE_URL, pgKey, themeColor);
    }

    /**
     * Get PG Theme Color
     */
    public String getThemeColor(Long facilityId) {
        return configService.getStringValue(facilityId, PGKeys.PG_THEME_COLOR, "#3B82F6");
    }

    /**
     * Get PG Key (Key ID) from ConfigService, falls back to default test key
     */
    public String getPgKey(Long facilityId) {
        return configService.getStringValue(facilityId, PGKeys.PG_KEY, DEFAULT_KEY_ID);
    }

    /**
     * Get PG Secret (Key Secret) from ConfigService, falls back to default test secret
     */
    public String getPgSecret(Long facilityId) {
        return configService.getStringValue(facilityId, PGKeys.PG_SECRET, DEFAULT_KEY_SECRET);
    }

    /**
     * Get Webhook Secret from ConfigService
     */
    public String getWebhookSecret(Long facilityId) {
        String secret = configService.getStringValue(facilityId, PGKeys.PG_WEBHOOK_SECRET).orElse(null);
        if (secret != null && !secret.isBlank()) return secret;
        throw ConfigurationException.missing(PGKeys.PG_WEBHOOK_SECRET, facilityId);
    }
}
