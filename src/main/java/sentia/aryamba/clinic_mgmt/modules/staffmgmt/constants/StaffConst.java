package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

public final class StaffConst {

    private StaffConst() {
    }

    // Table Name
    public static final String TBL_STAFF = "facility_staff";

    // Column Names
    public static final String COL_STAFF_ID = "staff_id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_BRANCH_ID = "branch_id";
    public static final String COL_STAFF_CODE = "staff_code";
    public static final String COL_USERNAME = "username";
    public static final String COL_FIRST_NAME = "first_name";
    public static final String COL_LAST_NAME = "last_name";
    public static final String COL_EMAIL = "email";
    public static final String COL_PHONE = "phone";
    public static final String COL_GENDER = "gender";
    public static final String COL_PASSWORD_HASH = "password_hash";
    public static final String COL_PROFILE_PICTURE_URL = "profile_picture_url";
    public static final String COL_SHOW_PROFILE_PICTURE = "show_profile_picture";
    public static final String COL_ROLE_ID = "role_id";

    // Length Constants (only those not already in EntityConst)
    public static final int STAFF_CODE_MAX_LEN = 32;
}
