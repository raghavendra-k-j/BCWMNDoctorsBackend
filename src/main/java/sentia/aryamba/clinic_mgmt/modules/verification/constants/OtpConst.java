package sentia.aryamba.clinic_mgmt.modules.verification.constants;

public final class OtpConst {

    private OtpConst() {
    }

    // Table name
    public static final String TBL_NAME = "verification_otp";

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
