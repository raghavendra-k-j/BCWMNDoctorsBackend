package sentia.aryamba.clinic_mgmt.modules.accountsetup.constants;

public final class AccountSetupConst {
    private AccountSetupConst() {}

    // Table
    public static final String TBL_ACCOUNT_SETUP = "account_setup";

    // Columns
    public static final String COL_ACCOUNT_SETUP_ID = "acst_account_setup_id";
    public static final String COL_FACILITY_ID = "acst_facility_id";
    public static final String COL_USER_TYPE = "acst_user_type";
    public static final String COL_USER_ID = "acst_user_id";
    public static final String COL_EMAIL = "acst_email";
    public static final String COL_PHONE = "acst_phone";
    public static final String COL_PRIMARY_VERIFICATION_MODE = "acst_primary_verification_mode";
    public static final String COL_EMAIL_VERIFIED_AT = "acst_email_verified_at";
    public static final String COL_EMAIL_VERIFICATION_SKIPPED_AT = "acst_email_verification_skipped_at";
    public static final String COL_CURRENT_EMAIL_VERIFICATION_SESSION_ID = "acst_current_email_verification_session_id";
    public static final String COL_PHONE_VERIFIED_AT = "acst_phone_verified_at";
    public static final String COL_PHONE_VERIFICATION_SKIPPED_AT = "acst_phone_verification_skipped_at";
    public static final String COL_CURRENT_PHONE_VERIFICATION_SESSION_ID = "acst_current_phone_verification_session_id";
    public static final String COL_PASSWORD_SETUP_COMPLETED_AT = "acst_password_setup_completed_at";
    public static final String COL_DOCTOR_PROFILE_SETUP_COMPLETED_AT = "acst_doctor_profile_setup_completed_at";
    public static final String COL_EXPIRES_AT = "acst_expires_at";
    public static final String COL_IP_ADDRESS = "acst_ip_address";
    public static final String COL_USER_AGENT = "acst_user_agent";
    public static final String COL_IS_ACTIVE = "acst_is_active";
    public static final String COL_TEMP_PASSWORD_HASH = "acst_temp_password_hash";
    public static final String COL_TEMP_DOCTOR_PROFILE_DATA = "acst_temp_doctor_profile_data";

    // Config
    public static final int USER_ID_MAX_LEN = 20;
}
