package sentia.aryamba.clinic_mgmt.modules.verification.constants;

/**
 * Constants for OTP entity including table/column names and validation limits.
 */
public final class OtpConst {

    private OtpConst() {
    }

    // Table name
    public static final String TBL_NAME = "verification_otp";

    // Validation limits
    /** Maximum length for delivery failure reason stored in database. */
    public static final int MAX_DELIVERY_FAIL_REASON_LENGTH = 250;

    // Column names
    public static final String COL_VERIFICATION_OTP_ID = "verification_otp_id";
    public static final String COL_VERIFICATION_ID = "verification_id";
    public static final String COL_OTP = "otp";
    public static final String COL_OTP_EXPIRES_AT = "otp_expires_at";
    public static final String COL_STATUS = "status";
    public static final String COL_ATTEMPTS = "attempts";
    public static final String COL_DELIVERY_STATUS = "delivery_status";
    public static final String COL_DELIVERY_FAIL_REASON = "delivery_fail_reason";
    public static final String COL_VERIFIED_AT = "verified_at";
    public static final String COL_CREATED_AT = "created_at";
}
