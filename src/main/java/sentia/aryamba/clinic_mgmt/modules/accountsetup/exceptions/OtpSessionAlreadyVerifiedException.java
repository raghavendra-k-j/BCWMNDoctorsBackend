package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when attempting to resend OTP for a session that is already verified.
 * Indicates the OTP session has been successfully verified and cannot be modified.
 */
public class OtpSessionAlreadyVerifiedException extends AccountSetupException {

    public OtpSessionAlreadyVerifiedException() {
        super("OTP session is already verified");
    }
}
