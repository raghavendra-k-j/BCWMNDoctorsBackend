package sentia.aryamba.clinic_mgmt.modules.patientvisits.exception;


public class VisitException extends RuntimeException {

    public VisitException(String message) {
        super(""+message);
    }

}
