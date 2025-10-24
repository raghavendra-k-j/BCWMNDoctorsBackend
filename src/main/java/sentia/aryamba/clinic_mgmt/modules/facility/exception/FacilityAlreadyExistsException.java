package sentia.aryamba.clinic_mgmt.modules.facility.exception;

// ------------------ Facility Already Exists ------------------
public  class FacilityAlreadyExistsException extends FacilityException {
    public FacilityAlreadyExistsException(Integer field, String value) {
        super("Facility already exists with " + field + ": " + value);
    }

    public FacilityAlreadyExistsException(String field, String value) {
        super("Facility already exists with " + field + ": " + value);
    }
}