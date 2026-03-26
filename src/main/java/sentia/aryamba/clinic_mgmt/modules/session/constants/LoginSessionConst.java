package sentia.aryamba.clinic_mgmt.modules.session.constants;

public final class LoginSessionConst {

    private LoginSessionConst() {
    }

    public static final String TBL_LOGIN_SESSION = "login_session";

    public static final String COL_SESSION_ID = "session_id";
    public static final String COL_USER_TYPE = "user_type";
    public static final String COL_STAFF_ID = "staff_id";
    public static final String COL_PATIENT_ID = "patient_id";

    public static final String COL_IDENTIFIER = "identifier";

    public static final String COL_SECRET_KEY = "secret_key";
    public static final String COL_LOGIN_AT = "login_at";
    public static final String COL_EXPIRES_AT = "expires_at";
    public static final String COL_LOGOUT_AT = "logout_at";

    public static final String COL_IP_ADDRESS = "ip_address";
    public static final String COL_USER_AGENT = "user_agent";

    public static final String COL_IS_ACTIVE = "is_active";
    public static final String COL_LOGOUT_REASON = "logout_reason";


    // Constraints
    public static final int SECRET_KEY_LEN = 32;
    public static final int IP_ADDRESS_MAX_LEN = 45;
    public static final int USER_AGENT_MAX_LEN = 255;
    public static final int LOGOUT_REASON_MAX_LEN = 50;

    // JWT Claim Keys
    public static final String CLAIM_USER_TYPE = "userType";
    public static final String CLAIM_FACILITY_ID = "facilityId";
    public static final String CLAIM_USER_ID = "userId";
    public static final String CLAIM_SESSION_ID = "sessionId";
    public static final String CLAIM_SESSION_SECRET = "sessionSecretKey";
    public static final String CLAIM_STAFF_ROLE_ID = "staffRoleId";
}
