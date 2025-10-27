package sentia.aryamba.clinic_mgmt.modules.facility_branch.exception;

public class FacilityBranchNotFoundException extends RuntimeException {

    public FacilityBranchNotFoundException() {
        super();
    }

    public FacilityBranchNotFoundException(String message) {
        super(message);
    }

    public FacilityBranchNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public FacilityBranchNotFoundException(Throwable cause) {
        super(cause);
    }
}
