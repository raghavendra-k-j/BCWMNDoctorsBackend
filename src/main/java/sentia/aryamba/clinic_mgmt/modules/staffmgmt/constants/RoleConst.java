package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

public final class RoleConst {

    private RoleConst() {
    }

    public static final String TBL_ROLE = "staff_role";

    public static final String COL_ROLE_ID = "staff_role_id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_BRANCH_ID = "branch_id";
    public static final String COL_TYPE = "srol_type";
    public static final String COL_IS_DEFAULT = "srol_is_default";
    public static final String COL_IS_SUPER_ADMIN = "srol_is_super_admin";
    public static final String COL_NAME = "srol_role_name";
    public static final String COL_DESCRIPTION = "srol_role_description";

    public static final int NAME_MAX_LEN = 150;
    public static final int TYPE_MAX_LEN = 50;
    public static final int DESCRIPTION_MAX_LEN = 255;
}
