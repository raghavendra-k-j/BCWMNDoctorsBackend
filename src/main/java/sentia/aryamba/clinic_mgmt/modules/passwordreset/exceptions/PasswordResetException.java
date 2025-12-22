package sentia.aryamba.clinic_mgmt.modules.passwordreset.exceptions;

import lombok.Getter;

/**
 * Exception thrown when password reset operations fail.
 */
@Getter
public class PasswordResetException extends RuntimeException {

    private final Reason reason;

    public enum Reason {
        /** User not found for the given identifier */
        USER_NOT_FOUND,
        /** Password reset via the requested channel is disabled */
        CHANNEL_DISABLED,
        /** Reset session not found */
        VERIFICATION_NOT_FOUND,
        /** OTP verification not completed before attempting password change */
        VERIFICATION_NOT_CONFIRMED,
        /** OTP has already been verified */
        ALREADY_VERIFIED,
        /** Invalid OTP code entered */
        INVALID_CODE,
        /** OTP has expired */
        OTP_EXPIRED,
        /** Maximum OTP input attempts exceeded */
        MAX_ATTEMPTS_EXCEEDED
    }

    public PasswordResetException(String message, Reason reason) {
        super(message);
        this.reason = reason;
    }
}
