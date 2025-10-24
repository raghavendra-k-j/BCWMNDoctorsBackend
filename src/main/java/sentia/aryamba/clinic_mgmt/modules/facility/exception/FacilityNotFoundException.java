package sentia.aryamba.clinic_mgmt.modules.facility.exception;

// ------------------ Facility Not Found ------------------
public  class FacilityNotFoundException extends FacilityException {
    public FacilityNotFoundException(Integer facilityId) {
        super("Facility not found with ID: " + facilityId);
    }

    public FacilityNotFoundException(String facilityname) {
        super("Facility not found with ID: " + facilityname);
    }
}