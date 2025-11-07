package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

public final class StaffConst {

    private StaffConst() {}

    // Table Name
    public static final String TBL_STAFF = "facility_staff";

    // Column Names
    public static final String COL_ID = "id";
    public static final String COL_CODE = "code";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_BRANCH_ID = "branch_id";
    public static final String COL_ROLE_ID = "role_id";

    public static final String COL_UID = "uid";
    public static final String COL_USERNAME = "username";
    public static final String COL_FIRST_NAME = "first_name";
    public static final String COL_LAST_NAME = "last_name";
    public static final String COL_EMAIL = "email";
    public static final String COL_PHONE = "phone";
    public static final String COL_GENDER = "gender";
    public static final String COL_PASSWORD_HASH = "password_hash";

    public static final String COL_PROFILE_PICTURE_URL = "profile_picture_url";
    public static final String COL_SHOW_PROFILE_PICTURE = "show_profile_picture";

    public static final String COL_USER_TAC_ACCEPT = "user_tac_accept";

    // Column Keys
    public static final String UK_FACILITY_STAFF_FAC_CODE = "uk_facility_staff_fac_code";
    public static final String UK_FACILITY_STAFF_UID                     = "uk_facility_staff_uid";
    public static final String UK_FACILITY_STAFF_FAC_BRANCH_USERNAME     = "uk_facility_staff_fac_branch_username";
    public static final String UK_FACILITY_STAFF_FAC_BRANCH_EMAIL        = "uk_facility_staff_fac_branch_email";

    public static final String FK_FACILITY_STAFF_FACILITY = "fk_facility_staff_facility";
    public static final String FK_FACILITY_STAFF_BRANCH   = "fk_facility_staff_branch";
    public static final String FK_FACILITY_STAFF_ROLE     = "fk_facility_staff_role";


    // Length Constants
    public static final int CODE_MAX_LEN = 32;

}
