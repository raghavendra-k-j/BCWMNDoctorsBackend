package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when an OTP session has expired.
 * Indicates the session exists but its expiry time has passed.
 */
public class OtpSessionExpiredException extends AccountSetupException {

    public OtpSessionExpiredException() {
        super("OTP session has expired");
    }
}
