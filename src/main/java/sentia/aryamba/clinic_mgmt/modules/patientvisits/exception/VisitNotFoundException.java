package sentia.aryamba.clinic_mgmt.modules.patientvisits.exception;

// ------------------ Visit Not Found ------------------
public  class VisitNotFoundException extends VisitException {
    public VisitNotFoundException(Integer womanId) {
        super("Visit not found with ID: " + womanId);
    }

    public VisitNotFoundException(String patientName) {
        super("Visit not found with ID: " + patientName);
    }
}