package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions;

public class CancelNotAllowedInThisStatusException extends CancelApptException {
    public CancelNotAllowedInThisStatusException(String message) {
        super(message);
    }
}
