package sentia.aryamba.clinic_mgmt.modules.verification.models;

/**
 * Status of a verification request.
 */
public enum VerificationStatus {

    /**
     * OTP has been sent and awaiting verification.
     */
    PENDING,

    /**
     * OTP verified successfully.
     */
    VERIFIED,

    /**
     * Request expired (validity period passed or superseded by new request).
     */
    EXPIRED
}
