package sentia.aryamba.clinic_mgmt.modules.otpsession.exceptions;

/**
 * Base runtime exception for OTP session domain failures.
 * Provides a common parent for otp session related errors.
 */
public abstract class OtpSessionException extends RuntimeException {

    protected OtpSessionException(String message) {
        super(message);
    }
}
