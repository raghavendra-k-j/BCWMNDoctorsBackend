package sentia.aryamba.clinic_mgmt.modules.verification.models;

/**
 * Status of a verification request.
 */
public enum VerificationStatus {
    /** Awaiting user to verify the code */
    PENDING,
    /** Code verified successfully */
    VERIFIED,
    /** Code expired due to timeout */
    EXPIRED,
    /** Code failed due to max attempts exceeded or other failure */
    FAILED,
}
