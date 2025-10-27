package sentia.aryamba.clinic_mgmt.modules.facility_branch.exception;

public class FacilityBranchInactiveException extends RuntimeException {

    public FacilityBranchInactiveException() {
        super();
    }

    public FacilityBranchInactiveException(String message) {
        super(message);
    }

    public FacilityBranchInactiveException(String message, Throwable cause) {
        super(message, cause);
    }

    public FacilityBranchInactiveException(Throwable cause) {
        super(cause);
    }
}