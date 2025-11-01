package sentia.aryamba.clinic_mgmt.modules.patient.exception;

// ------------------ Patient Already Exists ------------------
public  class PatientAlreadyExistsException extends PatientException {
    public PatientAlreadyExistsException(Integer field, String value) {
        super("Patient already exists with " + field + ": " + value);
    }

    public PatientAlreadyExistsException(String field, String value) {
        super("Patient already exists with " + field + ": " + value);
    }
}