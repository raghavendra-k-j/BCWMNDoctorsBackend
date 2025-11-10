package sentia.aryamba.clinic_mgmt.modules.patientvisits.exception;

// ------------------ Visit Already Exists ------------------
public  class VisitAlreadyExistsException extends VisitException {
    public VisitAlreadyExistsException(Integer field, String value) {
        super("Visit already exists with " + field + ": " + value);
    }

    public VisitAlreadyExistsException(String field, String value) {
        super("Visit already exists with " + field + ": " + value);
    }
}