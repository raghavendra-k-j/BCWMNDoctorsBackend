package sentia.aryamba.clinic_mgmt.modules.paymentgateway.constants;

/**
 * Configuration keys for payment gateway settings.
 */
public final class PGConfigKeys {

    /**
     * Razorpay Checkout Base URL
     */
    public static final String PG_RAZORPAY_CHECKOUT_URL = "https://checkout.razorpay.com";

    /**
     * Public Key for Razorpay (Key ID)
     */
    public static final String PG_RAZORPAY_KEY = "pg.razorpay.key-id";

    /**
     * Secret Key for Razorpay (Key Secret)
     */
    public static final String PG_RAZORPAY_SECRET = "pg.razorpay.key-secret";

    /**
     * Webhook Secret for Razorpay
     */
    public static final String PG_RAZORPAY_WEBHOOK_SECRET = "pg.razorpay.webhook-secret";

    /**
     * Theme color for Razorpay UI
     */
    public static final String PG_RAZORPAY_THEME_COLOR = "pg.razorpay.theme-color";

    private PGConfigKeys() {

    }
}
