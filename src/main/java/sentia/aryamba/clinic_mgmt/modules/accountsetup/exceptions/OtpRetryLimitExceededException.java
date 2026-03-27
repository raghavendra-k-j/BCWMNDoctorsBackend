package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when the maximum number of OTP retry attempts has been exceeded.
 * Indicates the user has made too many incorrect OTP attempts for this session.
 */
public class OtpRetryLimitExceededException extends AccountSetupException {

    public OtpRetryLimitExceededException() {
        super("Maximum OTP retry attempts exceeded. Please initiate a new verification session");
    }
}
