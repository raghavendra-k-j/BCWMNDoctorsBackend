package sentia.aryamba.clinic_mgmt.modules.appointment.exception;

// ------------------ Facility Already Exists ------------------
public  class AppointmentAlreadyExistsException extends AppoinmentException {
    public AppointmentAlreadyExistsException(Integer field, String value) {
        super("Facility already exists with " + field + ": " + value);
    }

    public AppointmentAlreadyExistsException(String field, String value) {
        super("Facility already exists with " + field + ": " + value);
    }
}