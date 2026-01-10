package sentia.aryamba.clinic_mgmt.modules.paymentgateway.exceptions;

import sentia.aryamba.clinic_mgmt.core.exception.AppException;

/**
 * Custom exception for payment gateway related errors.
 */
public class PaymentGatewayException extends AppException {

    /** Error code for when the gateway client fails to initialize */
    public static final String PG_INIT_FAILED = "PG_INIT_FAILED";

    /** Error code for when creating an order fails at the gateway */
    public static final String PG_ORDER_CREATION_FAILED = "PG_ORDER_CREATION_FAILED";

    /** Error code for invalid payment amount */
    public static final String PG_INVALID_AMOUNT = "PG_INVALID_AMOUNT";

    /** Error code for when payment signature verification fails */
    public static final String PG_SIGNATURE_VERIFICATION_FAILED = "PG_SIGNATURE_VERIFICATION_FAILED";

    public PaymentGatewayException(String message) {
        super(message);
    }

    public PaymentGatewayException(String message, String title, String detail) {
        super(message, title, detail);
    }
}
