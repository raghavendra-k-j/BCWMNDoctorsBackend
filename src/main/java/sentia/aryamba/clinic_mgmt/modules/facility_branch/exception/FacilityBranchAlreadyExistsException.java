package sentia.aryamba.clinic_mgmt.modules.facility_branch.exception;

public class FacilityBranchAlreadyExistsException extends RuntimeException {

    public FacilityBranchAlreadyExistsException() {
        super();
    }

    public FacilityBranchAlreadyExistsException(String message, String value) {
        super(message);
    }

    public FacilityBranchAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    public FacilityBranchAlreadyExistsException(Throwable cause) {
        super(cause);
    }
}
