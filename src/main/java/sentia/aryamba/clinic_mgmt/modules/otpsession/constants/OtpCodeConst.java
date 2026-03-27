package sentia.aryamba.clinic_mgmt.modules.otpsession.constants;

/* Constants for OTP Code table and columns */
public final class OtpCodeConst {

    // Table
    public static final String TBL_OTP_CODE = "otp_code";

    // Columns
    public static final String COL_OTP_CODE_ID = "otp_code_id";
    public static final String COL_OTP_SESSION_ID = "otp_session_id";
    public static final String COL_CODE = "otcd_code";
    public static final String COL_EXPIRES_AT = "otcd_expires_at";
    public static final String COL_EXPIRY_MINUTES = "otcd_expiry_minutes";
    public static final String COL_STATUS = "otcd_status";
    public static final String COL_VERIFIED_AT = "otcd_verified_at";

    // OTP configuration
    public static final int OTP_CODE_LENGTH = 6;

    private OtpCodeConst() {
    }
}