package sentia.aryamba.clinic_mgmt.modules.otpsession.exceptions;

/**
 * Thrown when an OTP code record cannot be found.
 * Indicates no code is available for the current OTP session context.
 */
public class OtpCodeNotFoundException extends OtpSessionException {

    public OtpCodeNotFoundException() {
        super("OTP code not found");
    }
}
