package sentia.aryamba.clinic_mgmt.modules.patient.exception;


public class PatientException extends RuntimeException {

    public PatientException(String message) {
        super(""+message);
    }

}
