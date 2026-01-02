package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

public final class StaffConst {

    private StaffConst() {
    }

    // Table Name
    public static final String TBL_STAFF = "facility_staff";

    // Column Names
    public static final String COL_STAFF_ID = "facility_staff_id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_BRANCH_ID = "branch_id";
    public static final String COL_USERNAME = "fstf_user_name";
    public static final String COL_FIRST_NAME = "fstf_first_name";
    public static final String COL_LAST_NAME = "fstf_last_name";
    public static final String COL_EMAIL = "fstf_email";
    public static final String COL_PHONE = "fstf_mobile_no";
    public static final String COL_GENDER = "fstf_gender";
    public static final String COL_PASSWORD_HASH = "fstf_password";
    public static final String COL_INIT_PASSWORD_CHANGED = "fstf_init_password_changed";
    public static final String COL_PROFILE_PICTURE_URL = "fstf_profile_picture_url";
    public static final String COL_SHOW_PROFILE_PICTURE = "fstf_show_profile_picture";
    public static final String COL_ROLE_ID = "staff_role_id";

    public static final String COL_EMAIL_VERIFIED = "fstf_is_email_verified";
    public static final String COL_EMAIL_VERIFIED_AT = "fstf_email_verified_at";
    public static final String COL_EMAIL_VERIFICATION_SKIPPED_AT = "fstf_email_verification_skipped_at";

    public static final String COL_PHONE_VERIFIED = "fstf_is_mobile_verified";
    public static final String COL_PHONE_VERIFIED_AT = "fstf_mobile_verified_at";
    public static final String COL_PHONE_VERIFICATION_SKIPPED_AT = "fstf_mobile_verification_skipped_at";


    // Length Constants (only those not already in EntityConst)
    public static final int STAFF_CODE_MAX_LEN = 32;
}
