package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

public final class RoleConst {

    private RoleConst() {}

    public static final String TBL_ROLE = "staff_role";

    public static final String COL_ID = "id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_BRANCH_ID = "branch_id";
    public static final String COL_TYPE = "type";
    public static final String COL_IS_DEFAULT = "is_default";
    public static final String COL_NAME = "name";
    public static final String COL_DESCRIPTION = "description";

    // Column Keys
    public static final String FK_STAFF_ROLE_FACILITY = "fk_staff_role_facility";
    public static final String FK_STAFF_ROLE_BRANCH   = "fk_staff_role_branch";


    public static final int NAME_MAX_LEN = 150;
    public static final int TYPE_MAX_LEN = 50;
    public static final int DESCRIPTION_MAX_LEN = 255;
}
