package sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.exceptions;


public class PaymentAlreadyAcceptedException extends AcceptPaymentException {
    public PaymentAlreadyAcceptedException(String message) {
        super(message);
    }
}
