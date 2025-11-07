package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

public class RoleTypePermissionConst {

    private RoleTypePermissionConst() {
    }

    // Table Name
    public static final String TBL_ROLE_TYPE_PERMISSION = "role_type_permission";

    // Column Names
    public static final String COL_ID = "id";
    public static final String COL_ROLE_TYPE = "role_type";
    public static final String COL_PERMISSION_ID = "permission_id";

    // Length Constants
    public static final int ROLE_TYPE_MAX_LEN = 50;

    public static final String UK_ROLE_TYPE_PERMISSION = "uk_role_type_permission";

}
