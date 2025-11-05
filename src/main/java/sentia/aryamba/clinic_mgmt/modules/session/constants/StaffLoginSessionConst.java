package sentia.aryamba.clinic_mgmt.modules.session.constants;

public final class StaffLoginSessionConst {

    private StaffLoginSessionConst() {}

    // Table Name
    public static final String TBL_STAFF_LOGIN_SESSION = "staff_login_session";

    // Column Names
    public static final String COL_ID = "id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_BRANCH_ID = "branch_id";
    public static final String COL_STAFF_ID = "staff_id";

    public static final String COL_IDENTIFIER_USED = "identifier_used";
    public static final String COL_EMAIL = "email";
    public static final String COL_USERNAME = "username";
    public static final String COL_PHONE = "phone";

    public static final String COL_SESSION_ID = "session_id";
    public static final String COL_LOGIN_AT = "login_at";
    public static final String COL_EXPIRES_AT = "expires_at";
    public static final String COL_LOGOUT_AT = "logout_at";

    public static final String COL_IP_ADDRESS = "ip_address";
    public static final String COL_USER_AGENT = "user_agent";

    public static final String COL_IS_ACTIVE = "is_active";

    // Column Keys
    public static final String UK_SESSION_ID = "uk_staff_login_session_id";

    // Length Constants (only those not coming from EntityConst)
    public static final int IDENTIFIER_USED_MAX_LEN = 150;
    public static final int SESSION_ID_LEN = 32;
    public static final int IP_ADDRESS_MAX_LEN = 45;
    public static final int USER_AGENT_MAX_LEN = 255;
}
