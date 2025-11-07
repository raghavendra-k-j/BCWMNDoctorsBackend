package sentia.aryamba.clinic_mgmt.modules.appointment.exception;


public class AppoinmentException extends RuntimeException {

    public AppoinmentException(String message) {
        super(""+message);
    }

}
