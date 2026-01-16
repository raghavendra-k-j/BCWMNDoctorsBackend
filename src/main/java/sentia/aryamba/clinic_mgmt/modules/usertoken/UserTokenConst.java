package sentia.aryamba.clinic_mgmt.modules.usertoken;

/**
 * Constants for the UserToken entity.
 */
public final class UserTokenConst {

    private UserTokenConst() {
    }

    // Table Name
    public static final String TBL_USER_TOKEN = "user_token";

    // Column Names - IDs & Foreign Keys
    public static final String COL_USER_TOKEN_ID = "user_token_id";
    public static final String COL_STAFF_ID = "staff_id";
    public static final String COL_PATIENT_ID = "patient_id";
    public static final String COL_FACILITY_ID = "facility_id";

    // Column Names - Data Fields (With UTKN Prefix)
    public static final String COL_USER_TYPE = "utkn_user_type";
    public static final String COL_TOKEN = "utkn_token";
    public static final String COL_EXPIRES_AT = "utkn_expires_at";
    public static final String COL_IS_ACTIVE = "utkn_is_active";
    public static final String COL_SHOULD_EXPIRE_AFTER_USE = "utkn_should_expire_after_use";
    public static final String COL_CREATED_AT = "created_at";

    // Constraints
    public static final int TOKEN_MAX_LEN = 255;
}