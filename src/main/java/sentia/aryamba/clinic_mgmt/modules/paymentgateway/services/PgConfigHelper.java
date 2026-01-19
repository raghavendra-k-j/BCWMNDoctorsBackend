package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.core.PgConfigKeys;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgUiData;

/**
 * Service helper for retrieving facility-specific Payment Gateway configurations.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class PgConfigHelper {

    private final ConfigService configService;

    // Default test credentials - TODO: Remove before production
    private static final String DEFAULT_RAZORPAY_KEY_ID = "rzp_test_RfxXxtymEhNaIH";
    private static final String DEFAULT_RAZORPAY_KEY_SECRET = "VdRFDOWBJYg9PhgNlDEAlPrz";
    private static final String DEFAULT_RAZORPAY_WEBHOOK_SECRET = "Env@June05";

    /**
     * Retrieves payment gateway UI data for a facility.
     * Code Review: COMPLETED
     */
    public PgUiData getPgUiData(@NotNull Long facilityId) {
        String pgKey = getRazorpayKey(facilityId);
        return new PgUiData(pgKey);
    }

    /**
     * Retrieves Razorpay Key ID for a facility.
     * Code Review: COMPLETED
     */
    public String getRazorpayKey(@NotNull Long facilityId) {
        return configService.getStringValue(facilityId, PgConfigKeys.PG_RAZORPAY_KEY, DEFAULT_RAZORPAY_KEY_ID);
    }

    /**
     * Retrieves Razorpay Key Secret for a facility.
     * Code Review: COMPLETED
     */
    public String getRazorpaySecret(@NotNull Long facilityId) {
        return configService.getStringValue(facilityId, PgConfigKeys.PG_RAZORPAY_SECRET, DEFAULT_RAZORPAY_KEY_SECRET);
    }

    /**
     * Retrieves Razorpay Webhook Secret for a facility.
     * Code Review: COMPLETED
     */
    public String getRazorpayWebhookSecret(@NotNull Long facilityId) {
        return configService.getStringValue(facilityId, PgConfigKeys.PG_RAZORPAY_WEBHOOK_SECRET, DEFAULT_RAZORPAY_WEBHOOK_SECRET);
    }
}
