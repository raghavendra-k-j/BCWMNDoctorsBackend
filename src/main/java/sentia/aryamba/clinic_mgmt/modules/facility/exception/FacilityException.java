package sentia.aryamba.clinic_mgmt.modules.facility.exception;


public class FacilityException extends RuntimeException {

    public FacilityException(String message) {
        super(""+message);
    }

}
