package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when the current OTP code has expired but the session is still valid.
 * Indicates the user should request a new OTP code via the resend endpoint.
 */
public class OtpCodeExpiredException extends AccountSetupException {

    public OtpCodeExpiredException() {
        super("OTP code has expired. Please request a new code");
    }
}
