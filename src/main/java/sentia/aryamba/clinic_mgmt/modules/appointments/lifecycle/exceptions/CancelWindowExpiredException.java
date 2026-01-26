package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions;

public class CancelWindowExpiredException extends CancelApptException {
    public CancelWindowExpiredException(String message) {
        super(message);
    }
}
