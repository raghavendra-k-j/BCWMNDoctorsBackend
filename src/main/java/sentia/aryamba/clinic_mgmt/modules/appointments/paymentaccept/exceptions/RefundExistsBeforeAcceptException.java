package sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.exceptions;


public class RefundExistsBeforeAcceptException extends AcceptPaymentException {

    public RefundExistsBeforeAcceptException(String message) {
        super(message);
    }
}
