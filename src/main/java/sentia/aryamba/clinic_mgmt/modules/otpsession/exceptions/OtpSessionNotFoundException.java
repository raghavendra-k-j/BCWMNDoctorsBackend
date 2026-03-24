package sentia.aryamba.clinic_mgmt.modules.otpsession.exceptions;

/**
 * Thrown when the requested OTP session does not exist.
 * Indicates the provided session identifier is invalid or expired.
 */
public class OtpSessionNotFoundException extends OtpSessionException {

    public OtpSessionNotFoundException() {
        super("OTP session not found");
    }
}