package sentia.aryamba.clinic_mgmt.modules.verification.exceptions;

import lombok.Getter;

@Getter
public class VerificationFailedException extends RuntimeException {

    private final Reason reason;

    /**
     * Reason for verification failure.
     */
    public enum Reason {
        /** Code provided does not match */
        INVALID_CODE,
        /** Code has expired */
        EXPIRED_CODE,
        /** Verification session not found */
        VERIFICATION_NOT_FOUND,
        /** Too many failed attempts */
        MAX_ATTEMPTS_EXCEEDED,
        /** Code was already verified */
        ALREADY_VERIFIED
    }

    public VerificationFailedException(String message, Reason reason) {
        super(message);
        this.reason = reason;
    }
}
