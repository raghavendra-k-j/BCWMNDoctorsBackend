package sentia.aryamba.clinic_mgmt.modules.passwordreset.constants;

/**
 * Database constants for the password reset module.
 */
public final class PasswordResetConst {

    private PasswordResetConst() {
    }

    // Table name
    public static final String TBL_NAME = "password_reset";

    // Column names
    public static final String COL_ID = "id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_STAFF_ID = "staff_id";
    public static final String COL_PATIENT_ID = "patient_id";
    public static final String COL_EMAIL = "email";
    public static final String COL_PHONE = "phone";
    public static final String COL_PHONE_OTP_CHANNEL = "phone_otp_channel";
    public static final String COL_CODE_HASH = "code_hash";
    public static final String COL_EXPIRES_AT = "expires_at";
    public static final String COL_STATUS = "status";
    public static final String COL_ATTEMPTS = "attempts";
    public static final String COL_IP_ADDRESS = "ip_address";
    public static final String COL_USER_AGENT = "user_agent";
    public static final String COL_CREATED_AT = "created_at";
    public static final String COL_UPDATED_AT = "updated_at";
}
