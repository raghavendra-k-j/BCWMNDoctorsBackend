package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when attempting to skip a verification step that is not allowed to be skipped.
 * This occurs when: (1) trying to skip primary verification, or (2) config requires verification.
 */
public class VerificationSkipNotAllowedException extends AccountSetupException {

    public VerificationSkipNotAllowedException() {
        super("Verification step cannot be skipped");
    }

    public VerificationSkipNotAllowedException(String reason) {
        super(reason);
    }
}
