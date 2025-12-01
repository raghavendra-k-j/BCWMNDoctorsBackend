package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

public class PermissionGroupConst {

    private PermissionGroupConst() {
    }

    // Table Name
    public static final String TBL_PERMISSION_GROUP = "permission_group";

    // Column Names
    public static final String COL_PERMISSION_GROUP_ID = "permission_group_id";
    public static final String COL_NAME = "prmg_name";
    public static final String COL_DISPLAY_ORDER = "prmg_display_order";

    // Length Constants
    public static final int PERMISSION_GROUP_ID_MAX_LEN = 100;
    public static final int NAME_MAX_LEN = 150;
}
