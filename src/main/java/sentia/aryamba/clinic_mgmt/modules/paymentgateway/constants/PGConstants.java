package sentia.aryamba.clinic_mgmt.modules.paymentgateway.constants;

import java.math.BigDecimal;

/**
 * Payment gateway constants.
 */
public final class PGConstants {

    public static final int RECEIPT_NUMBER_MAX_LENGTH = 40;
    public static final int MAX_NO_ORDER_NOTES_LENGTH = 15;
    public static final BigDecimal MIN_PG_AMOUNT = BigDecimal.ONE;
    public static final BigDecimal MAX_PG_AMOUNT = new BigDecimal("100000");

    /** Currency code for Indian Rupees */
    public static final String CURRENCY_INR = "INR";

    private PGConstants() {
        // Private constructor to prevent instantiation
    }
}
