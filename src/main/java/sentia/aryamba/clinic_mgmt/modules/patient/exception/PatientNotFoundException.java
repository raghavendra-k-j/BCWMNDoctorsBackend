package sentia.aryamba.clinic_mgmt.modules.patient.exception;

// ------------------ Patient Not Found ------------------
public  class PatientNotFoundException extends PatientException {
    public PatientNotFoundException(Integer womanId) {
        super("Patient not found with ID: " + womanId);
    }

    public PatientNotFoundException(String patientName) {
        super("Patient not found with ID: " + patientName);
    }
}