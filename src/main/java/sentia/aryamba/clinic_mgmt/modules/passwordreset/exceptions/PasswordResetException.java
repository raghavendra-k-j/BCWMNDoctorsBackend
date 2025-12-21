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
        /** Verification session not found */
        VERIFICATION_NOT_FOUND,
        /** Verification not completed */
        VERIFICATION_NOT_CONFIRMED,
        /** Verification was for a different purpose */
        INVALID_VERIFICATION_INTENT,
        /** Identifier in request doesn't match verification */
        IDENTIFIER_MISMATCH,
        /** The verification has already been consumed */
        VERIFICATION_CONSUMED
    }

    public PasswordResetException(String message, Reason reason) {
        super(message);
        this.reason = reason;
    }
}
