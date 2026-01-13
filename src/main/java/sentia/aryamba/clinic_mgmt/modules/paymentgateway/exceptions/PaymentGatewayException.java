package sentia.aryamba.clinic_mgmt.modules.paymentgateway.exceptions;

import sentia.aryamba.clinic_mgmt.core.exception.AppException;

/**
 * Custom exception for payment gateway related errors.
 */
public class PaymentGatewayException extends AppException {

    /**
     * Error code for when the gateway client fails to initialize
     */
    public static final String PG_CLIENT_INIT_FAILED = "PG_CLIENT_INIT_FAILED";

    /**
     * Error code for when creating an order fails at the gateway
     */
    public static final String PG_CREATE_ORDER_FAILED = "PG_CREATE_ORDER_FAILED";

    /**
     * Error code for when an invalid amount is provided while creating an order
     */
    public static final String PG_CREATE_ORDER_INVALID_AMOUNT = "PG_CREATE_ORDER_INVALID_AMOUNT";

    /**
     * Error code for when payment capture fails at the gateway
     */
    public static final String PG_PAYMENT_CAPTURE_FAILED = "PG_PAYMENT_CAPTURE_FAILED";

    /**
     * Error code for when refund creation fails at the gateway
     */
    public static final String PG_REFUND_CREATE_FAILED = "PG_REFUND_CREATE_FAILED";

    public PaymentGatewayException(String message) {
        super(message);
    }

}
