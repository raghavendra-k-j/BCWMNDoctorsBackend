package sentia.aryamba.clinic_mgmt.modules.otpsession.constants;

/* Constants for OTP Session table and columns */
public final class OtpSessionConst {
    // Table
    public static final String TBL_OTP_SESSION = "otp_session";
    // Columns
    public static final String COL_OTP_SESSION_ID = "otp_session_id";
    public static final String COL_EMAIL = "otsn_email";
    public static final String COL_PHONE = "otsn_phone";
    public static final String COL_DELIVERY_CHANNEL = "otsn_delivery_channel";
    public static final String COL_STATUS = "otsn_status";
    public static final String COL_CURRENT_OTP_CODE_ID = "otsn_current_otp_code_id";
    public static final String COL_EXPIRES_AT = "otsn_expires_at";
    public static final String COL_VERIFIED_AT = "otsn_verified_at";
    public static final String COL_RETRY_COUNT = "otsn_retry_count";
    public static final String COL_IP_ADDRESS = "otsn_ip_address";
    public static final String COL_USER_AGENT = "otsn_user_agent";

    private OtpSessionConst() {

    }
}